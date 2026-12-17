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
        public static final TagKey<Block> SOULBASED_BLOCKS;

        public static final TagKey<Block> SEEPING_SALLOW_BUTTONS;
        public static final TagKey<Block> SEEPING_SALLOW_DOORS;
        public static final TagKey<Block> SEEPING_SALLOW_FENCE_GATES;
        public static final TagKey<Block> SEEPING_SALLOW_FENCES;
        public static final TagKey<Block> SEEPING_SALLOW_HANGING_SIGNS;
        public static final TagKey<Block> SEEPING_SALLOW_LOGS;
        public static final TagKey<Block> SEEPING_SALLOW_PLANKS;
        public static final TagKey<Block> SEEPING_SALLOW_PRESSURE_PLATES;
        public static final TagKey<Block> SEEPING_SALLOW_SLABS;
        public static final TagKey<Block> SEEPING_SALLOW_STAIRS;
        public static final TagKey<Block> SEEPING_SALLOW_STANDING_SIGNS;
        public static final TagKey<Block> SEEPING_SALLOW_TRAPDOORS;
        public static final TagKey<Block> SEEPING_SALLOW_WALL_HANGING_SIGNS;
        public static final TagKey<Block> SEEPING_SALLOW_WALL_SIGNS;
        public static final TagKey<Block> SEEPING_SALLOW_SHELVES;
        public static final TagKey<Block> SEEPING_SALLOW_BLOCKS;

        public static final TagKey<Block> SLIPPERY;

        static {
            SOULBASED_BLOCKS = tag("soulstuff");

            SEEPING_SALLOW_BUTTONS = tag("seeping_sallow_buttons");
            SEEPING_SALLOW_DOORS = tag("seeping_sallow_doors");
            SEEPING_SALLOW_FENCE_GATES = tag("seeping_sallow_fence_gates");
            SEEPING_SALLOW_FENCES = tag("seeping_sallow_fences");
            SEEPING_SALLOW_HANGING_SIGNS = tag("seeping_sallow_hanging_signs");
            SEEPING_SALLOW_LOGS = tag("seeping_sallow_logs");
            SEEPING_SALLOW_PLANKS = tag("seeping_sallow_planks");
            SEEPING_SALLOW_PRESSURE_PLATES = tag("seeping_sallow_pressure_plates");
            SEEPING_SALLOW_SLABS = tag("seeping_sallow_slabs");
            SEEPING_SALLOW_STAIRS = tag("seeping_sallow_stairs");
            SEEPING_SALLOW_STANDING_SIGNS = tag("seeping_sallow_standing_signs");
            SEEPING_SALLOW_TRAPDOORS = tag("seeping_sallow_trapdoors");
            SEEPING_SALLOW_WALL_HANGING_SIGNS = tag("seeping_sallow_wall_hanging_signs");
            SEEPING_SALLOW_WALL_SIGNS = tag("seeping_sallow_wall_signs");
            SEEPING_SALLOW_SHELVES = tag("seeping_sallow_shelves");
            SEEPING_SALLOW_BLOCKS = tag("seeping_sallow_blocks");

            SLIPPERY = tag("slippery");
        }

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, Soulscorch.id(name));
        }
    }

    public static class Items {
        public static final TagKey<Item> SOULSTUFF;

        public static final TagKey<Item> SEEPING_SALLOW_ITEMS;
        public static final TagKey<Item> SEEPING_SALLOW_BLOCKS;
        public static final TagKey<Item> SEEPING_SALLOW_BUTTONS;
        public static final TagKey<Item> SEEPING_SALLOW_DOORS;
        public static final TagKey<Item> SEEPING_SALLOW_FENCE_GATES;
        public static final TagKey<Item> SEEPING_SALLOW_FENCES;
        public static final TagKey<Item> SEEPING_SALLOW_HANGING_SIGNS;
        public static final TagKey<Item> SEEPING_SALLOW_LOGS;
        public static final TagKey<Item> SEEPING_SALLOW_PLANKS;
        public static final TagKey<Item> SEEPING_SALLOW_PRESSURE_PLATES;
        public static final TagKey<Item> SEEPING_SALLOW_SLABS;
        public static final TagKey<Item> SEEPING_SALLOW_STAIRS;
        public static final TagKey<Item> SEEPING_SALLOW_SIGNS;
        public static final TagKey<Item> SEEPING_SALLOW_TRAPDOORS;
        public static final TagKey<Item> SEEPING_SALLOW_SHELVES;
        public static final TagKey<Item> SEEPING_SALLOW_BOATS;
        public static final TagKey<Item> NETHER_BOATS;

        public static final TagKey<Item> SALLOW_LOGS;
        public static final TagKey<Item> SEEPING_LOGS;

        static {
            SOULSTUFF = tag("soulstuff");

            SEEPING_SALLOW_ITEMS = tag("seeping_sallow_items");
            SEEPING_SALLOW_BLOCKS = tag("seeping_sallow_blocks");
            SEEPING_SALLOW_BUTTONS = tag("seeping_sallow_buttons");
            SEEPING_SALLOW_DOORS = tag("seeping_sallow_doors");
            SEEPING_SALLOW_FENCE_GATES = tag("seeping_sallow_fence_gates");
            SEEPING_SALLOW_FENCES = tag("seeping_sallow_fences");
            SEEPING_SALLOW_HANGING_SIGNS = tag("seeping_sallow_hanging_signs");
            SEEPING_SALLOW_LOGS = tag("seeping_sallow_logs");
            SEEPING_SALLOW_PLANKS = tag("seeping_sallow_planks");
            SEEPING_SALLOW_PRESSURE_PLATES = tag("seeping_sallow_pressure_plates");
            SEEPING_SALLOW_SLABS = tag("seeping_sallow_slabs");
            SEEPING_SALLOW_STAIRS = tag("seeping_sallow_stairs");
            SEEPING_SALLOW_SIGNS = tag("seeping_sallow_signs");
            SEEPING_SALLOW_TRAPDOORS = tag("seeping_sallow_trapdoors");
            SEEPING_SALLOW_SHELVES = tag("seeping_sallow_shelves");
            SEEPING_SALLOW_BOATS = tag("seeping_sallow_boats");
            NETHER_BOATS = tag("nether_boats");

            SALLOW_LOGS = tag("sallow_logs");
            SEEPING_LOGS = tag("seeping_logs");
        }

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Soulscorch.id(name));
        }
    }

    public static class Entities {
        public static final TagKey<EntityType<?>> SOULSCORCH_ENTITIES;

        public static final TagKey<EntityType<?>> PHOBIAS_OF_PIGLINS;
        public static final TagKey<EntityType<?>> SEEPING_SALLOW_BOATS;
        public static final TagKey<EntityType<?>> NETHER_BOATS;
        public static final TagKey<EntityType<?>> UNINTERESTING;
        public static final TagKey<EntityType<?>> HYTODOM_IGNORES;

        static {
            SOULSCORCH_ENTITIES = tag("soulscorch_entities");
            PHOBIAS_OF_PIGLINS = tag("phobias_of_piglins");
            SEEPING_SALLOW_BOATS = tag("seeping_sallow_boats");
            NETHER_BOATS = tag("nether_boats");
            UNINTERESTING = tag("uninteresting");
            HYTODOM_IGNORES = tag("hytodom_ignores");
        }

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, Soulscorch.id(name));
        }
    }

    public static class Biomes {
        public static final TagKey<Biome> SOUL_BIOMES;

        static {
            SOUL_BIOMES = tag("soul_biomes");
        }

        private static TagKey<Biome> tag(String name) {
            return TagKey.create(Registries.BIOME, Soulscorch.id(name));
        }
    }
}