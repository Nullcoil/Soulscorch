package net.nullcoil.soulscorch.entity.client.jellyfish;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class JellyfishRenderState extends LivingEntityRenderState {
    // Per Hytodom: these must not be static, or every Hytodom draws with whichever one was extracted last.
    public final AnimationState IDLE = new AnimationState();
    public float velocityX;
    public float velocityY;
    public float velocityZ;
    public float bodyYaw;
    public float spinSpeed;
    public boolean isAlive;
}