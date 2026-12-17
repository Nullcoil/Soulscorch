package net.nullcoil.soulscorch.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.nullcoil.soulscorch.Soulscorch;

public class ModTags {
    public static class Blocks {
        public static final TagKey<Block> SOULBASED_BLOCKS = tag("soulstuff");

        public static final TagKey<Block> SEEPING_SALLOW_BUTTONS = tag("seeping_sallow_buttons");
        public static final TagKey<Block> SEEPING_SALLOW_DOORS = tag("seeping_sallow_doors");
        public static final TagKey<Block> SEEPING_SALLOW_FENCE_GATES = tag("seeping_sallow_fence_gates");
        public static final TagKey<Block> SEEPING_SALLOW_FENCES = tag("seeping_sallow_fences");
        public static final TagKey<Block> SEEPING_SALLOW_HANGING_SIGNS = tag("seeping_sallow_hanging_signs");
        public static final TagKey<Block> SEEPING_SALLOW_LOGS = tag("seeping_sallow_logs");
        public static final TagKey<Block> SEEPING_SALLOW_PLANKS = tag("seeping_sallow_planks");
        public static final TagKey<Block> SEEPING_SALLOW_PRESSURE_PLATES = tag("seeping_sallow_pressure_plates");
        public static final TagKey<Block> SEEPING_SALLOW_SLABS = tag("seeping_sallow_slabs");
        public static final TagKey<Block> SEEPING_SALLOW_STAIRS = tag("seeping_sallow_stairs");
        public static final TagKey<Block> SEEPING_SALLOW_STANDING_SIGNS = tag("seeping_sallow_standing_signs");
        public static final TagKey<Block> SEEPING_SALLOW_TRAPDOORS = tag("seeping_sallow_trapdoors");
        public static final TagKey<Block> SEEPING_SALLOW_WALL_HANGING_SIGNS = tag("seeping_sallow_wall_hanging_signs");
        public static final TagKey<Block> SEEPING_SALLOW_WALL_SIGNS = tag("seeping_sallow_wall_signs");
        public static final TagKey<Block> SEEPING_SALLOW_SHELVES = tag("seeping_sallow_shelves");
        public static final TagKey<Block> SEEPING_SALLOW_BLOCKS = tag("seeping_sallow_blocks");

        public static final TagKey<Block> SLIPPERY = tag("slippery");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, Soulscorch.id(name));
        }
    }

    public static class Items {
        public static final TagKey<Item> SOULBASED_ITEMS = tag("soulstuff");
        public static final TagKey<Item> SEEPING_SALLOW_ITEMS = tag("seeping_sallow_items");
        public static final TagKey<Item> SEEPING_SALLOW_BLOCKS = tag("seeping_sallow_blocks");
        public static final TagKey<Item> SEEPING_SALLOW_BUTTONS = tag("seeping_sallow_buttons");
        public static final TagKey<Item> SEEPING_SALLOW_DOORS = tag("seeping_sallow_doors");
        public static final TagKey<Item> SEEPING_SALLOW_FENCE_GATES = tag("seeping_sallow_fence_gates");
        public static final TagKey<Item> SEEPING_SALLOW_FENCES = tag("seeping_sallow_fences");
        public static final TagKey<Item> SEEPING_SALLOW_HANGING_SIGNS = tag("seeping_sallow_hanging_signs");
        public static final TagKey<Item> SEEPING_SALLOW_LOGS = tag("seeping_sallow_logs");
        public static final TagKey<Item> SEEPING_SALLOW_PLANKS = tag("seeping_sallow_planks");
        public static final TagKey<Item> SEEPING_SALLOW_PRESSURE_PLATES = tag("seeping_sallow_pressure_plates");
        public static final TagKey<Item> SEEPING_SALLOW_SLABS = tag("seeping_sallow_slabs");
        public static final TagKey<Item> SEEPING_SALLOW_STAIRS = tag("seeping_sallow_stairs");
        public static final TagKey<Item> SEEPING_SALLOW_STANDING_SIGNS = tag("seeping_sallow_signs");
        public static final TagKey<Item> SEEPING_SALLOW_TRAPDOORS = tag("seeping_sallow_trapdoors");
        public static final TagKey<Item> SEEPING_SALLOW_SHELVES = tag("seeping_sallow_shelves");
        public static final TagKey<Item> SEEPING_SALLOW_BOATS = tag("seeping_sallow_boats");
        public static final TagKey<Item> NETHER_BOATS = tag("nether_boats");

        public static final TagKey<Item> SALLOW_LOGS = tag("sallow_logs");
        public static final TagKey<Item> SEEPING_LOGS = tag("seeping_logs");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Soulscorch.id(name));
        }
    }

    public static class Entities {
        public static final TagKey<EntityType<?>> SOULSCORCH_ENTITIES = tag("soulscorch_entities");
        public static final TagKey<EntityType<?>> PHOBIAS_OF_PIGLINS = tag("phobias_of_piglins");
        public static final TagKey<EntityType<?>> SEEPING_SALLOW_BOATS = tag("seeping_sallow_boats");
        public static final TagKey<EntityType<?>> NETHER_BOATS = tag("nether_boats");
        public static final TagKey<EntityType<?>> UNINTERESTING = tag("uninteresting");
        public static final TagKey<EntityType<?>> HYTODOM_IGNORES = tag("hytodom_ignores");

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, Soulscorch.id(name));
        }
    }

    public static class Biomes {
        public static final TagKey<Biome> SOUL_BIOMES = tag("soul_biomes");

        private static TagKey<Biome> tag(String name) {
            return TagKey.create(Registries.BIOME, Soulscorch.id(name));
        }
    }
}