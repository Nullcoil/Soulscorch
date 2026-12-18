package net.nullcoil.soulscorch.entity.client.companion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.CatRenderState;

@Environment(EnvType.CLIENT)
public class SoulCatRenderState extends CatRenderState {
    public boolean shieldSpinning;
    public float shieldSpin;
}
