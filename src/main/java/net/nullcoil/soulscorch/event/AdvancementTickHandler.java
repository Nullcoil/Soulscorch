package net.nullcoil.soulscorch.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.advancement.ModCriteriaTriggers;
import net.nullcoil.soulscorch.block.ModBlocks;
import net.nullcoil.soulscorch.entity.vehicle.NetherBoat;
import net.nullcoil.soulscorch.entity.vehicle.NetherChestBoat;

import java.util.Map;
import java.util.WeakHashMap;

public class AdvancementTickHandler {
    private static final double STYX_DISTANCE = 500.0;
    private static final double MAX_STEP = 5.0;

    private record Crossing(int boatId, Vec3 lastPos, double distance) {}

    private static final Map<ServerPlayer, Crossing> CROSSINGS = new WeakHashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(AdvancementTickHandler::tick);
    }

    private static void tick(MinecraftServer server) {
        boolean checkStatues = server.getTickCount() % 20 == 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            tickCrossing(player);
            if (checkStatues && hasOwnStatue(player)) {
                ModCriteriaTriggers.WHAT_A_RELIEF.trigger(player);
            }
        }
    }

    private static void tickCrossing(ServerPlayer player) {
        Entity boat = player.getVehicle();
        if (!(boat instanceof NetherBoat || boat instanceof NetherChestBoat)
                || player.level().dimension() != Level.NETHER) {
            CROSSINGS.remove(player);
            return;
        }

        Vec3 pos = boat.position();
        Crossing last = CROSSINGS.get(player);
        double distance = 0.0;
        if (last != null && last.boatId() == boat.getId()) {
            distance = last.distance();
            double step = Math.hypot(pos.x - last.lastPos().x, pos.z - last.lastPos().z);
            // Longer steps are teleports
            if (boat.isInLava() && step < MAX_STEP) distance += step;
        }

        if (distance >= STYX_DISTANCE) {
            ModCriteriaTriggers.STYX_AND_STONES.trigger(player);
            distance = 0.0;
        }
        CROSSINGS.put(player, new Crossing(boat.getId(), pos, distance));
    }

    private static boolean hasOwnStatue(ServerPlayer player) {
        return player.getInventory().contains((ItemStack stack) -> {
            if (!stack.is(ModBlocks.PLAYER_STATUE.asItem())) return false;
            ResolvableProfile owner = stack.get(DataComponents.PROFILE);
            return owner != null && player.getUUID().equals(owner.partialProfile().id());
        });
    }
}
