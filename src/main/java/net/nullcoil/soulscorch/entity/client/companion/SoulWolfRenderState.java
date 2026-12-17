package net.nullcoil.soulscorch.entity.client.companion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class SoulWolfRenderState extends WolfRenderState {
    public boolean isHead;
    public boolean headVisible;
    public Vec3 headOffset = Vec3.ZERO;
    public float headYaw;
    public float headPitch;
}
