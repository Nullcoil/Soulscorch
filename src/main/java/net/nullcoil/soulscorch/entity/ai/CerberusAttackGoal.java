package net.nullcoil.soulscorch.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Head one, head two, teleport, bite until the target gets away, repeat. */
public class CerberusAttackGoal extends Goal {
    private enum Phase { FIRST_HEAD, SECOND_HEAD, TELEPORT, REGROW, BITE }

    private static final int WINDUP = 15;
    private static final int REGROW_TICKS = 40;
    private static final int BITE_COOLDOWN = 15;
    private static final int GIVE_UP_BITING = 30;
    private static final double OWNER_RECALL_RANGE = 24.0;

    private final SoulborneWolf wolf;
    private Phase phase = Phase.FIRST_HEAD;
    private int timer;
    private int outOfReach;

    public CerberusAttackGoal(SoulborneWolf wolf) {
        this.wolf = wolf;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.wolf.getTarget();
        return this.wolf.isCerberusLeader() && !this.wolf.isOrderedToSit() && target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.enter(Phase.FIRST_HEAD, WINDUP);
    }

    @Override
    public void stop() {
        this.wolf.recallHeads();
        this.wolf.getNavigation().stop();
    }

    private void enter(Phase phase, int timer) {
        this.phase = phase;
        this.timer = timer;
        this.outOfReach = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.wolf.getTarget();
        if (target == null || !(this.wolf.level() instanceof ServerLevel level)) return;

        LivingEntity owner = this.wolf.getOwner();
        if (owner != null && this.wolf.distanceToSqr(owner) > OWNER_RECALL_RANGE * OWNER_RECALL_RANGE) {
            this.wolf.tryToTeleportToOwner();
            if (this.wolf.getTarget() == null) return;
        }

        this.wolf.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.timer > 0) this.timer--;

        switch (this.phase) {
            case FIRST_HEAD -> this.tickLaunch(level, target, 0, Phase.SECOND_HEAD);
            case SECOND_HEAD -> this.tickLaunch(level, target, 1, Phase.TELEPORT);
            case TELEPORT -> {
                if (this.timer > 0) return;
                if (this.teleportTo(level, target)) {
                    this.wolf.recallHeads();
                    this.enter(Phase.BITE, 0);
                } else {
                    this.enter(Phase.REGROW, REGROW_TICKS);
                }
            }
            case REGROW -> {
                if (this.timer > 0) return;
                this.wolf.recallHeads();
                this.enter(Phase.FIRST_HEAD, WINDUP);
            }
            case BITE -> this.tickBite(level, target);
        }
    }

    private void tickLaunch(ServerLevel level, LivingEntity target, int slot, Phase next) {
        if (!this.wolf.getSensing().hasLineOfSight(target)) {
            this.wolf.getNavigation().moveTo(target, 1.0);
            return;
        }
        this.wolf.getNavigation().stop();
        if (this.timer > 0) return;
        this.wolf.launchHead(level, slot, target);
        this.enter(next, WINDUP);
    }

    private void tickBite(ServerLevel level, LivingEntity target) {
        this.wolf.getNavigation().moveTo(target, 1.0);
        if (!this.wolf.isWithinMeleeAttackRange(target)) {
            if (++this.outOfReach > GIVE_UP_BITING) this.enter(Phase.FIRST_HEAD, WINDUP);
            return;
        }
        this.outOfReach = 0;
        if (this.timer > 0) return;
        this.wolf.doHurtTarget(level, target);
        this.timer = BITE_COOLDOWN;
    }

    private boolean teleportTo(ServerLevel level, LivingEntity target) {
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = this.wolf.getRandom().nextInt(5) - 2;
            int dy = this.wolf.getRandom().nextInt(3) - 1;
            int dz = this.wolf.getRandom().nextInt(5) - 2;
            if (dx == 0 && dz == 0) continue;

            BlockPos pos = target.blockPosition().offset(dx, dy, dz);
            BlockPos floor = pos.below();
            if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) continue;
            if (!level.getFluidState(pos).isEmpty()) continue;

            Vec3 spot = Vec3.atBottomCenterOf(pos);
            Vec3 move = spot.subtract(this.wolf.position());
            if (!level.noCollision(this.wolf, this.wolf.getBoundingBox().move(move))) continue;

            Vec3 from = this.wolf.position();
            this.wolf.teleportTo(spot.x, spot.y, spot.z);
            this.wolf.getNavigation().stop();
            SoulborneTeleport.particles(this.wolf, from);
            level.playSound(null, spot.x, spot.y, spot.z,
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.6F, 0.7F);
            return true;
        }
        return false;
    }
}
