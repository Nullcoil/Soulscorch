package net.nullcoil.soulscorch.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.effect.ModEffects;
import net.nullcoil.soulscorch.entity.ModEntities;
import net.nullcoil.soulscorch.item.ModItems;
import net.nullcoil.soulscorch.mixin.cat.CatInvoker;
import net.nullcoil.soulscorch.util.ModTags;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

// TODO: Make the Soulborne Cat have 9 tails total.

public class SoulborneCat extends Cat {
    private static final EntityDataAccessor<Boolean> SHIELD_SPINNING =
            SynchedEntityData.defineId(SoulborneCat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LIVES =
            SynchedEntityData.defineId(SoulborneCat.class, EntityDataSerializers.INT);

    public static final int MAX_LIVES = 9;

    public static final float SHIELD_SPIN_TICKS_PER_TURN = 9.0F;
    private static final int SHIELD_SPIN_MAX_TICKS = 100;
    // testing: spin after every teleport to the owner, until the shield itself exists
    public static final boolean SPIN_ON_FOLLOW_TELEPORT = false;

    private int shieldSpinTicks;

    private static final double SHIELD_SEARCH_RADIUS = 16.0;
    private static final double SHIELD_MAX_OWNER_DISTANCE = 24.0;
    private static final int SHIELD_LOOKAHEAD_TICKS = 10;
    private static final double SHIELD_DISTANCE = 1.5;
    private static final double SHIELD_MIN_DISTANCE = 0.75;
    private static final int SHIELD_COOLDOWN = 10;
    // one cat per projectile
    private static final Map<Projectile, SoulborneCat> CLAIMED = new WeakHashMap<>();

    private int shieldCooldown;
    private int clientSpinTicks = -1;
    private float clientSpinEnd = -1.0F;

    public SoulborneCat(EntityType<? extends Cat> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELD_SPINNING, false);
        builder.define(LIVES, MAX_LIVES);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Lives", this.getLives());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setLives(input.getIntOr("Lives", MAX_LIVES));
    }

    public int getLives() {
        return this.entityData.get(LIVES);
    }

    public void setLives(int lives) {
        this.entityData.set(LIVES, Mth.clamp(lives, 1, MAX_LIVES));
    }

    public boolean onLastLife() {
        return this.getLives() <= 1;
    }

    // for the shield: never on her last life
    public boolean canShield() {
        return !this.isBaby() && !this.isInSittingPose() && !this.onLastLife();
    }

    // called instead of the totem check when she would die; void and /kill still kill
    public boolean spendLife(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || this.onLastLife()) return false;
        this.setLives(this.getLives() - 1);
        this.setHealth(this.getMaxHealth());
        this.removeAllEffects();
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + this.getBbHeight() / 2.0, this.getZ(),
                    24, this.getBbWidth() / 2.0, this.getBbHeight() / 2.0, this.getBbWidth() / 2.0, 0.05);
            CatSoundVariant sounds = (CatSoundVariant) this.getSoundVariant().value();
            SoundEvent hiss = this.isBaby() ? sounds.babySounds().hissSound().value() : sounds.adultSounds().hissSound().value();
            this.playSound(hiss, 1.0F, 0.8F);
            this.announceLives("life_lost");
        }
        return true;
    }

    public void startShieldSpin() {
        if (this.isBaby() || this.level().isClientSide()) return;
        this.entityData.set(SHIELD_SPINNING, true);
        this.shieldSpinTicks = 0;
    }

    public boolean isShieldSpinning() {
        return this.entityData.get(SHIELD_SPINNING);
    }

    // degrees, or -1 when not spinning; finishes the current turn after landing
    public float getShieldSpin(float partialTick) {
        if (this.clientSpinTicks < 0) return -1.0F;
        float angle = (this.clientSpinTicks + partialTick) * 360.0F / SHIELD_SPIN_TICKS_PER_TURN;
        return this.clientSpinEnd >= 0.0F ? Math.min(angle, this.clientSpinEnd) : angle;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ModItems.SOUL_SHARD) || !this.isTame() || !this.isOwnedBy(player) || this.getLives() >= MAX_LIVES) {
            return super.mobInteract(player, hand);
        }
        if (this.level() instanceof ServerLevel level) {
            this.usePlayerItem(player, hand, stack);
            this.setLives(this.getLives() + 1);
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + this.getBbHeight() / 2.0, this.getZ(),
                    12, this.getBbWidth() / 2.0, this.getBbHeight() / 2.0, this.getBbWidth() / 2.0, 0.02);
            CatSoundVariant sounds = (CatSoundVariant) this.getSoundVariant().value();
            this.playSound(this.isBaby() ? sounds.babySounds().purreowSound().value() : sounds.adultSounds().purrSound().value(), 1.0F, 1.0F);
            this.announceLives("life_gained");
        }
        return InteractionResult.SUCCESS;
    }

    private void announceLives(String event) {
        if (!(this.getOwner() instanceof ServerPlayer owner)) return;
        int lives = this.getLives();
        String key = "entity.soulscorch.soulborne_cat." + event + (lives == 1 ? ".one" : "");
        Component name = this.hasCustomName() ? this.getCustomName() : Component.translatable("entity.soulscorch.soulborne_cat.tamed");
        owner.sendSystemMessage(Component.translatable(key, name, lives));
    }

    private void tickShield() {
        if (this.shieldCooldown > 0) {
            this.shieldCooldown--;
            return;
        }
        if (!this.isTame() || !this.canShield() || this.isPassenger()) return;
        if (!(this.getOwner() instanceof Player owner) || owner.level() != this.level() || owner.isSpectator()) return;
        if (this.distanceToSqr(owner) > SHIELD_MAX_OWNER_DISTANCE * SHIELD_MAX_OWNER_DISTANCE) return;

        AABB search = owner.getBoundingBox().inflate(SHIELD_SEARCH_RADIUS);
        for (Projectile projectile : this.level().getEntitiesOfClass(Projectile.class, search, p -> this.isThreat(p, owner))) {
            Vec3 spot = this.shieldSpot(projectile, owner);
            if (spot == null) continue;
            CLAIMED.put(projectile, this);
            this.shieldAt(spot);
            return;
        }
    }

    private boolean isThreat(Projectile projectile, Player owner) {
        if (!projectile.isAlive() || CLAIMED.containsKey(projectile)) return false;
        if (projectile.getDeltaMovement().lengthSqr() < 0.01) return false;
        Entity shooter = projectile.getOwner();
        if (!(shooter instanceof Mob) || shooter == this) return false;
        return !(shooter instanceof OwnableEntity ownable && owner.equals(ownable.getOwner()));
    }

    // where to stand so the projectile hits her first, or null if it won't hit the owner soon
    private @Nullable Vec3 shieldSpot(Projectile projectile, Player owner) {
        AABB target = owner.getBoundingBox().inflate(0.3);
        Vec3 pos = projectile.position();
        Vec3 velocity = projectile.getDeltaMovement();
        double travelled = 0.0;
        for (int i = 0; i < SHIELD_LOOKAHEAD_TICKS; i++) {
            Vec3 next = pos.add(velocity);
            if (this.level().clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile)).getType() != HitResult.Type.MISS) return null;
            Optional<Vec3> hit = target.clip(pos, next);
            if (hit.isPresent()) {
                Vec3 back = pos.subtract(next).normalize();
                double before = travelled + hit.get().distanceTo(pos);
                double distance = Math.min(SHIELD_DISTANCE, before - SHIELD_MIN_DISTANCE);
                for (double d = distance; d >= SHIELD_MIN_DISTANCE; d -= 0.25) {
                    Vec3 center = hit.get().add(back.scale(d));
                    Vec3 feet = center.subtract(0.0, this.getBbHeight() / 2.0, 0.0);
                    if (this.level().noCollision(this, this.getBoundingBox().move(feet.subtract(this.position())))) return feet;
                }
                return null;
            }
            travelled += velocity.length();
            pos = next;
            velocity = velocity.subtract(0.0, projectile.getGravity(), 0.0);
        }
        return null;
    }

    private void shieldAt(Vec3 feet) {
        Vec3 before = this.position();
        this.getNavigation().stop();
        this.teleportTo(feet.x, feet.y, feet.z);
        this.setDeltaMovement(Vec3.ZERO);
        SoulborneTeleport.particles(this, before);
        this.startShieldSpin();
        this.shieldCooldown = SHIELD_COOLDOWN;
    }

    private void tickShieldSpin() {
        boolean spinning = this.isShieldSpinning();
        if (!this.level().isClientSide()) {
            if (!spinning) return;
            this.shieldSpinTicks++;
            boolean landed = this.shieldSpinTicks > 1 && (this.onGround() || this.isInWater());
            if (landed || this.shieldSpinTicks > SHIELD_SPIN_MAX_TICKS) this.entityData.set(SHIELD_SPINNING, false);
            return;
        }
        if (spinning) {
            if (this.clientSpinTicks < 0) this.clientSpinTicks = 0;
            else this.clientSpinTicks++;
            this.clientSpinEnd = -1.0F;
            return;
        }
        if (this.clientSpinTicks < 0) return;
        this.clientSpinTicks++;
        float angle = this.clientSpinTicks * 360.0F / SHIELD_SPIN_TICKS_PER_TURN;
        if (this.clientSpinEnd < 0.0F) this.clientSpinEnd = Mth.ceil(angle / 360.0F) * 360.0F;
        if (angle >= this.clientSpinEnd) {
            this.clientSpinTicks = -1;
            this.clientSpinEnd = -1.0F;
        }
    }

    @Override
    protected float getBlockSpeedFactor() {
        BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
        BlockState blockState = this.level().getBlockState(pos);
        if (blockState.is(ModTags.Blocks.SOULBASED_BLOCKS)) { return 1.2F; }
        return super.getBlockSpeedFactor();
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    public void tick() {
        super.tick();
        this.tickShieldSpin();
        if (!this.level().isClientSide()) this.tickShield();
        if(!this.level().isClientSide() &&
        this.isTame() &&
        !this.isInSittingPose() &&
        this.getOwner() instanceof Player player) {
            player.addEffect(new MobEffectInstance(ModEffects.CAT_BUFF,
                    20,
                    0,
                    false,
                    false,
                    true));
            if(player.hasEffect(ModEffects.SOULSCORCH)) player.removeEffect(ModEffects.SOULSCORCH);
        }
    }

    @Override
    public void tryToTeleportToOwner() {
        Vec3 before = this.position();
        super.tryToTeleportToOwner();
        if (!this.position().equals(before)) {
            SoulborneTeleport.particles(this, before);
            if (SPIN_ON_FOLLOW_TELEPORT) this.startShieldSpin();
        }
    }

    @Override
    public SoundEvent getAmbientSound() {
        if(this.level().getBiome(this.getOnPos()).is(ModTags.Biomes.SOUL_BIOMES) && this.isTame()) {
            return this.isBaby() ? ((CatSoundVariant) this.getSoundVariant().value()).babySounds().purreowSound().value() : ((CatSoundVariant) this.getSoundVariant().value()).adultSounds().purrSound().value();
        }

        return super.getAmbientSound();
    }

    @Override
    @Nullable
    public Cat getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        Cat cat = (Cat) ModEntities.SOULBORNE_CAT.create(serverLevel, EntitySpawnReason.BREEDING);
        if(cat != null && ageableMob instanceof Cat cat2) {
            if (this.random.nextBoolean()) {
                ((CatInvoker) cat).invokeSetVariant(this.getVariant());
            } else {
                ((CatInvoker) cat).invokeSetVariant(cat2.getVariant());
            }

            if (this.isTame()) {
                cat.setOwner(this.getOwner());
                cat.setTame(true, true);
                DyeColor dyeColor = this.getCollarColor();
                DyeColor dyeColor2 = cat2.getCollarColor();
                ((CatInvoker) cat).invokeSetCollarColor(DyeColor.getMixedColor(serverLevel, dyeColor, dyeColor2));
            }
        }

        return cat;
    }
}
