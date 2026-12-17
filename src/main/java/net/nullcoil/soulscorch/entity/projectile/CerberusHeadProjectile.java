package net.nullcoil.soulscorch.entity.projectile;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.entity.ModEntities;
import net.nullcoil.soulscorch.entity.ai.SoulborneWolf;
import org.jspecify.annotations.Nullable;

public class CerberusHeadProjectile extends AbstractHurtingProjectile {
    private static final float DAMAGE = 6.0F;
    private static final double LAUNCH_SPEED = 0.9;
    private static final int LIFETIME = 60;

    private @Nullable LivingEntity target;

    public CerberusHeadProjectile(EntityType<? extends AbstractHurtingProjectile> type, Level level) {
        super(type, level);
    }

    public CerberusHeadProjectile(Level level, SoulborneWolf wolf, Vec3 from, LivingEntity target) {
        super(ModEntities.CERBERUS_HEAD, wolf, target.getBoundingBox().getCenter().subtract(from), level);
        this.target = target;
        this.setPos(from.x, from.y, from.z);
        this.setDeltaMovement(target.getBoundingBox().getCenter().subtract(from).normalize().scale(LAUNCH_SPEED));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount > LIFETIME) this.burst();
    }

    // Only its target, so it flies through its owner, their pets and any bystanders
    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity == this.target && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(this.level() instanceof ServerLevel level)) return;

        Entity hit = result.getEntity();
        LivingEntity wolf = this.getOwner() instanceof LivingEntity living ? living : null;
        hit.hurtServer(level, this.damageSources().mobProjectile(this, wolf), DAMAGE);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) this.burst();
    }

    private void burst() {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(),
                    20, 0.2, 0.2, 0.2, 0.08);
        }
        this.discard();
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    // Would otherwise block its owner's attacks, and could be punched away
    @Override
    public boolean isPickable() {
        return false;
    }
}
