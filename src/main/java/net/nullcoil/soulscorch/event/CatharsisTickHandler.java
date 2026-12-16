package net.nullcoil.soulscorch.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.nullcoil.nidalib.attribute.Corruption;
import net.nullcoil.soulscorch.enchantment.ModEnchantments;
import net.nullcoil.soulscorch.world.biome.ModBiomes;

public class CatharsisTickHandler {
    private static final int INTERVAL_SECONDS = 60;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Once a second
            if (server.getTickCount() % 20 != 0) return;
            long currentSecond = server.getTickCount() / 20;

            var enchantmentLookup = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Holder<Enchantment> catharsis = enchantmentLookup.get(ModEnchantments.CATHARSIS).orElse(null);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isAlive()) continue;

                ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
                int level = catharsis == null || chestplate.isEmpty() ? 0
                        : EnchantmentHelper.getItemEnchantmentLevel(catharsis, chestplate);

                // The Caverns' ambient Corruption cancels one level of Catharsis
                if (player.level().getBiome(player.blockPosition()).is(ModBiomes.SOULVORE_CAVERNS)) level--;

                if (level < 0) {
                    if (currentSecond % INTERVAL_SECONDS == 0 && !player.isCreative() && !player.isSpectator()) {
                        Corruption.add(player, 1.0D);
                    }
                } else if (level > 0 && currentSecond % (INTERVAL_SECONDS / level) == 0
                        && Corruption.get(player) > 0.0D) {
                    Corruption.remove(player, 1.0D);
                    chestplate.hurtAndBreak(1, player, EquipmentSlot.CHEST);
                }
            }
        });
    }
}
