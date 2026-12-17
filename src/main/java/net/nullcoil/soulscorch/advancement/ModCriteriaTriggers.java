// ModCriteriaTriggers.java
package net.nullcoil.soulscorch.advancement;


import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.PlayerTrigger;

public class ModCriteriaTriggers {
    public static final PlayerTrigger BLAZT_BLASTER =
            CriteriaTriggers.register("soulscorch:blazt_blaster", new PlayerTrigger());

    public static final PlayerTrigger OIIA_OIIA =
            CriteriaTriggers.register("soulscorch:oiia_oiia", new PlayerTrigger());

    public static final PlayerTrigger TIME_BOMB =
            CriteriaTriggers.register("soulscorch:time_bomb", new PlayerTrigger());

    public static final PlayerTrigger FLOATED =
            CriteriaTriggers.register("soulscorch:wait_im_floated", new PlayerTrigger());

    public static final PlayerTrigger GROUP_CHAT =
            CriteriaTriggers.register("soulscorch:group_chat", new PlayerTrigger());

    public static final PlayerTrigger WHAT_A_RELIEF =
            CriteriaTriggers.register("soulscorch:what_a_relief", new PlayerTrigger());

    public static final PlayerTrigger STYX_AND_STONES =
            CriteriaTriggers.register("soulscorch:styx_and_stones", new PlayerTrigger());

    public static final PlayerTrigger UNFORTUNATE_EVENTS =
            CriteriaTriggers.register("soulscorch:unfortunate_events", new PlayerTrigger());

    public static final PlayerTrigger CERBERUS =
            CriteriaTriggers.register("soulscorch:cerberus", new PlayerTrigger());

    public static void register() {} // called in mod init to classload
}