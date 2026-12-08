package net.nullcoil.soulscorch.sound;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;
import net.nullcoil.soulscorch.Soulscorch;

/**
 * Jukebox songs are a datapack registry: each key here points at
 * data/soulscorch/jukebox_song/&lt;name&gt;.json, which holds the sound event,
 * length, comparator output and description.
 */
public class ModJukeboxSongs {
    public static final ResourceKey<JukeboxSong> NOVICE = key("novice");

    private static ResourceKey<JukeboxSong> key(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, Soulscorch.id(name));
    }
}
