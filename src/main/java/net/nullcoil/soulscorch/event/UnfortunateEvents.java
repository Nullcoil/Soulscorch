package net.nullcoil.soulscorch.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.nullcoil.soulscorch.advancement.ModCriteriaTriggers;
import net.nullcoil.soulscorch.entity.ModEntities;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class UnfortunateEvents {
    private static final int WINDOW_TICKS = 1200;

    // Dying makes a new ServerPlayer, so it also starts this over
    private static final Map<ServerPlayer, Map<EntityType<?>, Integer>> LAST_HURT = new WeakHashMap<>();

    public static void onHurt(ServerPlayer player, DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker == null || !player.isAlive()) return;

        Set<EntityType<?>> culprits = Set.of(
                ModEntities.SOULLESS, ModEntities.RESTLESS, ModEntities.HEEDLESS, ModEntities.HYTODOM);
        if (!culprits.contains(attacker.getType())) return;

        int now = player.level().getServer().getTickCount();
        Map<EntityType<?>, Integer> hurtBy = LAST_HURT.computeIfAbsent(player, p -> new HashMap<>());
        hurtBy.put(attacker.getType(), now);
        hurtBy.values().removeIf(tick -> now - tick > WINDOW_TICKS);

        if (hurtBy.size() == culprits.size()) {
            ModCriteriaTriggers.UNFORTUNATE_EVENTS.trigger(player);
        }
    }
}
