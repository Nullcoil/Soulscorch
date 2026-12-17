package net.nullcoil.soulscorch.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Soul fire where a Soulborne pet teleports from and to, like an Enderman's particles. */
final class SoulborneTeleport {
    private static final int PARTICLES = 32;

    private SoulborneTeleport() {}

    static void particles(Entity pet, Vec3 from) {
        if (!(pet.level() instanceof ServerLevel level)) return;
        burst(level, pet, from);
        burst(level, pet, pet.position());
    }

    private static void burst(ServerLevel level, Entity pet, Vec3 pos) {
        double height = pet.getBbHeight() / 2.0;
        double width = pet.getBbWidth() / 2.0;
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + height, pos.z,
                PARTICLES, width, height, width, 0.04);
    }
}
