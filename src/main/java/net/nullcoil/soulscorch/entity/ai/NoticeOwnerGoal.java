package net.nullcoil.soulscorch.entity.ai;

import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;

/** The wolf's usual glance at a nearby player. If that's its owner, its spare heads go and circle them. */
public class NoticeOwnerGoal extends LookAtPlayerGoal {
    private final SoulborneWolf wolf;

    public NoticeOwnerGoal(SoulborneWolf wolf) {
        super(wolf, Player.class, 8.0F);
        this.wolf = wolf;
    }

    @Override
    public void start() {
        super.start();
        if (this.lookAt instanceof Player player && player == this.wolf.getOwner()) {
            this.wolf.noticeOwner(player);
        }
    }
}
