// ModCriteriaTriggers.java
package net.nullcoil.soulscorch.advancement;


import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.PlayerTrigger;

public class ModCriteriaTriggers {
    public static final PlayerTrigger OIIA_OIIA =
            CriteriaTriggers.register("soulscorch:oiia_oiia", new PlayerTrigger());

    public static final PlayerTrigger TIME_BOMB =
            CriteriaTriggers.register("soulscorch:time_bomb", new PlayerTrigger());

    public static final PlayerTrigger FLOATED =
            CriteriaTriggers.register("soulscorch:wait_im_floated", new PlayerTrigger());

    public static void register() {} // called in mod init to classload
}