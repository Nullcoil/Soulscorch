package net.nullcoil.soulscorch.entity.ai;

import it.crystalnest.prometheus.api.FireManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.Soulscorch;
import net.nullcoil.soulscorch.advancement.ModCriteriaTriggers;
import net.nullcoil.soulscorch.effect.ModEffects;
import net.nullcoil.soulscorch.entity.ModEntities;
import net.nullcoil.soulscorch.entity.projectile.CerberusHeadProjectile;
import net.nullcoil.soulscorch.fire.ModFire;
import net.nullcoil.soulscorch.mixin.wolf.WolfInvoker;
import net.nullcoil.soulscorch.util.ModTags;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class SoulborneWolf extends Wolf {
    private static final EntityDataAccessor<Integer> CERBERUS_LEADER =
            SynchedEntityData.defineId(SoulborneWolf.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEAD_FLAGS =
            SynchedEntityData.defineId(SoulborneWolf.class, EntityDataSerializers.INT);

    private static final int NO_LEADER = -1;
    private static final int FLAG_SECOND = 1;
    private static final int FLAG_ORBITING = 2;
    private static final int FLAG_GONE = 4;
    private static final int FLAG_FIGHTING = 8;

    private static final double FORM_RANGE = 16.0;
    private static final float CERBERUS_DAMAGE_TAKEN = 1.0F / 3.0F;
    private static final double ORBIT_START = 5.0;
    private static final double ORBIT_STOP = 7.0;
    private static final float ORBIT_BLEND_SPEED = 0.05F;

    private static final int ORBIT_TICKS = 80;
    private static final double ORBIT_RADIUS = 0.9;
    // Not a multiple of ORBIT_TICKS, or each head would be at the same height every lap
    private static final int BOB_TICKS = 50;
    private static final double BESIDE_BOB = 0.05;
    private static final double ORBIT_BOB = 0.15;

    private static final double GLANCE_RANGE = 8.0;
    private static final float MAX_GLANCE_YAW = 100.0F;
    private static final float MAX_GLANCE_PITCH = 50.0F;
    private static final float GLANCE_SPEED = 0.15F;

    // None of this is saved: after a reload they're three normal wolves that merge again
    private @Nullable SoulborneWolf leader;
    private final @Nullable SoulborneWolf[] heads = new SoulborneWolf[2];

    private long followingSince;

    private boolean orbiting;

    // Client only
    private float orbitBlend;
    private float orbitBlendO;
    private float glanceYaw;
    private float glanceYawO;
    private float glancePitch;
    private float glancePitchO;
    private float restYaw;
    private float restPitch;
    private int glanceTicks;
    private @Nullable LivingEntity glanceAt;

    /** Where a floating head is and which way it faces. */
    public record HeadPose(Vec3 pos, float yaw, float pitch) {}

    public SoulborneWolf(EntityType<? extends Wolf> entityType, Level level) {
        super(entityType, level);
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CERBERUS_LEADER, NO_LEADER);
        builder.define(HEAD_FLAGS, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new CerberusAttackGoal(this));
        this.goalSelector.removeAllGoals(goal -> goal instanceof LookAtPlayerGoal);
        this.goalSelector.addGoal(10, new NoticeOwnerGoal(this));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("FollowingSince", this.followingSince);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.followingSince = input.getLongOr("FollowingSince", 0L);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.tickCerberus(serverLevel);
        } else {
            this.tickHeadClient();
        }
        if(!this.level().isClientSide() &&
                this.isTame() &&
                !this.isInSittingPose() &&
                this.getOwner() instanceof Player player) {
            player.addEffect(new MobEffectInstance(ModEffects.DOG_BUFF,
                    20,
                    0,
                    false,
                    false,
                    true));
            if(player.hasEffect(ModEffects.SOULSCORCH)) player.removeEffect(ModEffects.SOULSCORCH);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        boolean result = super.doHurtTarget(level, entity);
        if(result) FireManager.setOnFire(entity, 5, ModFire.SOUL_FIRE_TYPE);
        return result;
    }

    @Override
    @Nullable
    public Wolf getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        Wolf wolf = (Wolf) ModEntities.SOULBORNE_WOLF.create(serverLevel, EntitySpawnReason.BREEDING);
        if(wolf != null && ageableMob instanceof Wolf wolf2) {
            if (this.random.nextBoolean()) {
                ((WolfInvoker) wolf).invokeSetVariant(((WolfInvoker)this).invokeGetVariant());
            } else {
                ((WolfInvoker) wolf).invokeSetVariant(((WolfInvoker)wolf2).invokeGetVariant());
            }

            if (this.isTame()) {
                wolf.setOwner(this.getOwner());
                wolf.setTame(true, true);
                DyeColor dyeColor = this.getCollarColor();
                DyeColor dyeColor2 = wolf2.getCollarColor();
                ((WolfInvoker) wolf).invokeSetCollarColor(DyeColor.getMixedColor(serverLevel, dyeColor, dyeColor2));
            }
        }

        return wolf;
    }

    @Override
    public @NonNull Identifier getTexture() {
        Identifier TAMED = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/king.png");
        Identifier ANGRY = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/soulwolf_angry.png");
        Identifier WILD  = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/soulwolf.png");

        Identifier BABY = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/soulwolf_baby.png");
        Identifier BABY_ANGRY = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/soulwolf_angry_baby.png");
        Identifier BABY_TAMED = Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulwolf/soulwolf_tame_baby.png");
        if (this.isBaby()) {
            if (this.isTame()) {
                return BABY_TAMED;
            } else {
                return this.isAngry() ? BABY_ANGRY : BABY;
            }
        } else {
            if (this.isTame()) {
                return TAMED;
            } else {
                return this.isAngry() ? ANGRY : WILD;
            }
        }
    }

    // ---- Cerberus ----

    public boolean isCerberusHead() {
        return this.entityData.get(CERBERUS_LEADER) != NO_LEADER;
    }

    /** Server only. */
    public boolean isCerberusLeader() {
        return this.heads[0] != null && this.heads[1] != null;
    }

    public boolean isHeadGone() {
        return this.hasHeadFlag(FLAG_GONE);
    }

    public int getHeadSlot() {
        return this.hasHeadFlag(FLAG_SECOND) ? 1 : 0;
    }

    /** The wolf this head belongs to. Works on both sides. */
    public @Nullable SoulborneWolf getCerberusLeader() {
        return this.level().getEntity(this.entityData.get(CERBERUS_LEADER)) instanceof SoulborneWolf wolf ? wolf : null;
    }

    private boolean hasHeadFlag(int flag) {
        return (this.entityData.get(HEAD_FLAGS) & flag) != 0;
    }

    private void setHeadFlag(int flag, boolean on) {
        int flags = this.entityData.get(HEAD_FLAGS);
        this.entityData.set(HEAD_FLAGS, on ? flags | flag : flags & ~flag);
    }

    /**
     * This head's pose for drawing, or null if its wolf isn't loaded. Client only.
     *
     * @param orbitHeight how far above the owner's eyes it circles
     */
    public @Nullable HeadPose getHeadPose(float partialTick, double orbitHeight) {
        HeadPose base = this.getBasePose(partialTick, orbitHeight);
        if (base == null) return null;
        return new HeadPose(base.pos(),
                base.yaw() + Mth.lerp(partialTick, this.glanceYawO, this.glanceYaw),
                Mth.lerp(partialTick, this.glancePitchO, this.glancePitch));
    }

    private @Nullable HeadPose getBasePose(float partialTick, double orbitHeight) {
        SoulborneWolf leader = this.getCerberusLeader();
        if (leader == null) return null;

        int slot = this.getHeadSlot();
        long time = this.level().getGameTime();
        double bob = Mth.sin((time % BOB_TICKS + partialTick) / BOB_TICKS * Mth.TWO_PI + slot * Mth.PI);

        float yaw = Mth.rotLerp(partialTick, leader.yBodyRotO, leader.yBodyRot);
        Vec3 pos = besideWolf(leader.getPosition(partialTick), yaw, slot).add(0.0, bob * BESIDE_BOB, 0.0);

        float blend = Mth.lerp(partialTick, this.orbitBlendO, this.orbitBlend);
        if (blend > 0.0F && this.getOwner() instanceof Player owner) {
            blend = blend * blend * (3.0F - 2.0F * blend);
            float angle = (time % ORBIT_TICKS + partialTick) / ORBIT_TICKS * 360.0F + slot * 180.0F;
            float radians = angle * Mth.DEG_TO_RAD;
            Vec3 orbit = owner.getPosition(partialTick).add(
                    Mth.cos(radians) * ORBIT_RADIUS,
                    owner.getEyeHeight() + orbitHeight + bob * ORBIT_BOB,
                    Mth.sin(radians) * ORBIT_RADIUS);
            pos = pos.lerp(orbit, blend);
            yaw = Mth.rotLerp(blend, yaw, angle);
        }
        return new HeadPose(pos, yaw, 0.0F);
    }

    private void tickHeadClient() {
        this.orbitBlendO = this.orbitBlend;
        this.glanceYawO = this.glanceYaw;
        this.glancePitchO = this.glancePitch;
        if (!this.isCerberusHead()) {
            this.orbitBlend = this.orbitBlendO = 0.0F;
            this.glanceYaw = this.glanceYawO = this.glancePitch = this.glancePitchO = 0.0F;
            this.glanceAt = null;
            this.glanceTicks = 0;
            return;
        }

        this.orbitBlend = Mth.clamp(this.orbitBlend
                + (this.hasHeadFlag(FLAG_ORBITING) ? ORBIT_BLEND_SPEED : -ORBIT_BLEND_SPEED), 0.0F, 1.0F);

        SoulborneWolf leader = this.getCerberusLeader();
        HeadPose base = this.getBasePose(1.0F, 0.1);
        if (leader == null || base == null) return;

        float wantedYaw;
        float wantedPitch;
        if (this.hasHeadFlag(FLAG_FIGHTING)) {
            // All three heads on the target
            this.glanceTicks = 0;
            wantedYaw = Mth.wrapDegrees(leader.yHeadRot - base.yaw());
            wantedPitch = leader.getXRot();
        } else {
            if (--this.glanceTicks <= 0) this.pickGlance(base.pos());
            wantedYaw = this.restYaw;
            wantedPitch = this.restPitch;
            if (this.glanceAt != null && this.glanceAt.isAlive()) {
                Vec3 to = this.glanceAt.getEyePosition().subtract(base.pos());
                wantedYaw = Mth.wrapDegrees((float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG) - base.yaw());
                wantedPitch = (float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
                // Behind it or too far: look ahead until the next glance
                if (Math.abs(wantedYaw) > MAX_GLANCE_YAW || to.lengthSqr() > GLANCE_RANGE * GLANCE_RANGE * 2.0) {
                    this.glanceAt = null;
                    wantedYaw = this.restYaw;
                    wantedPitch = this.restPitch;
                }
            }
        }
        wantedYaw = Mth.clamp(wantedYaw, -MAX_GLANCE_YAW, MAX_GLANCE_YAW);
        wantedPitch = Mth.clamp(wantedPitch, -MAX_GLANCE_PITCH, MAX_GLANCE_PITCH);
        this.glanceYaw += (wantedYaw - this.glanceYaw) * GLANCE_SPEED;
        this.glancePitch += (wantedPitch - this.glancePitch) * GLANCE_SPEED;
    }

    /** Each head picks for itself: something nearby, straight ahead, or just somewhere else. */
    private void pickGlance(Vec3 from) {
        this.glanceAt = null;
        this.restYaw = 0.0F;
        this.restPitch = 0.0F;
        this.glanceTicks = 25 + this.random.nextInt(60);

        float roll = this.random.nextFloat();
        if (roll < 0.45F) {
            List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(from, from).inflate(GLANCE_RANGE),
                    entity -> entity.isAlive() && !entity.isSpectator() && !entity.isInvisible()
                            && !(entity instanceof SoulborneWolf wolf && wolf.isCerberusHead()));
            if (!nearby.isEmpty()) {
                this.glanceAt = nearby.get(this.random.nextInt(nearby.size()));
                return;
            }
        }
        if (roll < 0.8F) {
            this.restYaw = (this.random.nextFloat() - 0.5F) * 130.0F;
            this.restPitch = (this.random.nextFloat() - 0.5F) * 50.0F;
        }
    }

    /** Where a head floats beside its wolf, given the wolf's position and body yaw. */
    public static Vec3 besideWolf(Vec3 wolfPos, float bodyYaw, int slot) {
        float yaw = bodyYaw * Mth.DEG_TO_RAD;
        double side = slot == 0 ? 0.5 : -0.5;
        double forward = 0.35;
        return wolfPos.add(
                -Mth.sin(yaw) * forward - Mth.cos(yaw) * side,
                0.8,
                Mth.cos(yaw) * forward - Mth.sin(yaw) * side);
    }

    private void tickCerberus(ServerLevel level) {
        if (!this.isTame() || this.isOrderedToSit()) {
            this.followingSince = 0L;
        } else if (this.followingSince == 0L) {
            this.followingSince = Math.max(1L, level.getGameTime());
        }

        if (this.isCerberusHead()) {
            this.tickAsHead();
        } else if (this.isCerberusLeader()) {
            this.tickAsLeader();
        } else if (this.tickCount % 20 == 0) {
            this.tryFormCerberus(level);
        }
    }

    private boolean canJoinCerberus(Player owner) {
        return this.isAlive() && this.isTame() && !this.isBaby() && !this.isOrderedToSit()
                && !this.isLeashed() && !this.isPassenger() && this.getOwner() == owner;
    }

    private void tryFormCerberus(ServerLevel level) {
        if (!(this.getOwner() instanceof ServerPlayer owner) || owner.level() != level) return;

        List<SoulborneWolf> pack = level.getEntitiesOfClass(SoulborneWolf.class,
                owner.getBoundingBox().inflate(FORM_RANGE), wolf -> wolf.canJoinCerberus(owner));
        // One Cerberus per owner
        if (pack.size() < 3 || pack.stream().anyMatch(wolf -> wolf.isCerberusHead() || wolf.isCerberusLeader())) return;

        // Named wolves lead first, then whichever has followed the longest
        List<SoulborneWolf> order = pack.stream().sorted(
                Comparator.comparing((SoulborneWolf wolf) -> !wolf.hasCustomName())
                        .thenComparingLong(wolf -> wolf.followingSince)
                        .thenComparingInt(Entity::getId)).toList();
        if (order.get(0) != this) return;

        for (int slot = 0; slot < 2; slot++) {
            SoulborneWolf head = order.get(slot + 1);
            this.heads[slot] = head;
            head.becomeHead(this, slot);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WITHER_AMBIENT, SoundSource.NEUTRAL, 0.5F, 1.6F);
        ModCriteriaTriggers.CERBERUS.trigger(owner);
    }

    private void becomeHead(SoulborneWolf leader, int slot) {
        this.puff();
        this.leader = leader;
        this.entityData.set(HEAD_FLAGS, slot == 1 ? FLAG_SECOND : 0);
        this.entityData.set(CERBERUS_LEADER, leader.getId());
        this.noPhysics = true;
        this.setTarget(null);
        this.getNavigation().stop();
    }

    private void becomeWolf() {
        this.leader = null;
        this.entityData.set(CERBERUS_LEADER, NO_LEADER);
        this.entityData.set(HEAD_FLAGS, 0);
        this.noPhysics = false;
        this.resetFallDistance();
        this.puff();
    }

    private void tickAsHead() {
        SoulborneWolf leader = this.leader;
        if (leader == null || !leader.isAlive() || leader.level() != this.level()
                || leader.heads[this.getHeadSlot()] != this || this.isOrderedToSit()) {
            this.becomeWolf();
            return;
        }
        this.setPos(leader.getX(), leader.getY(), leader.getZ());
        this.setDeltaMovement(Vec3.ZERO);
        this.resetFallDistance();
    }

    private void tickAsLeader() {
        if (!(this.getOwner() instanceof Player owner) || !this.canJoinCerberus(owner)
                || !this.ownsHead(this.heads[0]) || !this.ownsHead(this.heads[1])) {
            for (int slot = 0; slot < 2; slot++) {
                SoulborneWolf head = this.heads[slot];
                this.heads[slot] = null;
                if (head != null && head.leader == this) head.becomeWolf();
            }
            this.orbiting = false;
            return;
        }

        // Started by NoticeOwnerGoal
        boolean fighting = this.getTarget() != null;
        if (fighting || owner.isSpectator() || owner.level() != this.level()
                || this.distanceToSqr(owner) > ORBIT_STOP * ORBIT_STOP) {
            this.orbiting = false;
        }
        for (SoulborneWolf head : this.heads) {
            head.setHeadFlag(FLAG_ORBITING, this.orbiting);
            head.setHeadFlag(FLAG_FIGHTING, fighting);
        }
    }

    /** The wolf just looked at its owner: send the heads over, if they're close enough. */
    void noticeOwner(Player owner) {
        if (this.isCerberusLeader() && this.distanceToSqr(owner) < ORBIT_START * ORBIT_START) this.orbiting = true;
    }

    private boolean ownsHead(@Nullable SoulborneWolf head) {
        return head != null && head.isAlive() && head.leader == this;
    }

    void launchHead(ServerLevel level, int slot, LivingEntity target) {
        SoulborneWolf head = this.heads[slot];
        if (head == null || head.isHeadGone()) return;

        Vec3 from = besideWolf(this.position(), this.yBodyRot, slot);
        level.addFreshEntity(new CerberusHeadProjectile(level, this, from, target));
        level.playSound(null, from.x, from.y, from.z, SoundEvents.WITHER_SHOOT, SoundSource.NEUTRAL, 0.6F, 1.4F);
        head.setHeadFlag(FLAG_GONE, true);
    }

    void recallHeads() {
        for (SoulborneWolf head : this.heads) {
            if (head == null || !head.isHeadGone()) continue;
            head.setHeadFlag(FLAG_GONE, false);
            if (this.level() instanceof ServerLevel level) {
                Vec3 pos = besideWolf(this.position(), this.yBodyRot, head.getHeadSlot());
                level.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 10, 0.15, 0.15, 0.15, 0.02);
            }
        }
    }

    private void puff() {
        if (!(this.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(0.5), this.getZ(),
                12, 0.3, 0.3, 0.3, 0.03);
    }

    @Override
    public void tryToTeleportToOwner() {
        Vec3 before = this.position();
        super.tryToTeleportToOwner();
        if (this.position().equals(before)) return;

        SoulborneTeleport.particles(this, before);
        if (this.isCerberusLeader()) {
            this.stopBeingAngry();
            this.setTarget(null);
        }
    }

    // A head is still a real wolf, kept out of harm's way inside its leader

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (this.isCerberusHead()) return false;
            if (this.isCerberusLeader()) amount *= CERBERUS_DAMAGE_TAKEN;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected boolean isImmobile() {
        return this.isCerberusHead() || super.isImmobile();
    }

    @Override
    public void travel(Vec3 input) {
        if (!this.isCerberusHead()) super.travel(input);
    }

    @Override
    public boolean isPickable() {
        return !this.isCerberusHead() && super.isPickable();
    }

    @Override
    public boolean isPushable() {
        return !this.isCerberusHead() && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (!this.isCerberusHead()) super.doPush(entity);
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !this.isCerberusHead() && super.canBeSeenAsEnemy();
    }
}
