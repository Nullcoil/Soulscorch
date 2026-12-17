package net.nullcoil.soulscorch.entity.client.companion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class CerberusHeadRenderState extends EntityRenderState {
    public float yaw;
    public float pitch;
}
