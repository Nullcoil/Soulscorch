package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.nullcoil.soulscorch.Soulscorch;

@Environment(EnvType.CLIENT)
public class SoulWolfEmissiveLayer extends RenderLayer<WolfRenderState, WolfModel> {
    private static final Identifier TAMED_EMISSIVE = Soulscorch.id("textures/entity/soulwolf/king_emissive.png");

    public SoulWolfEmissiveLayer(RenderLayerParent<WolfRenderState, WolfModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       WolfRenderState state, float yRot, float xRot) {
        // Only tamed adults have an emissive texture; only tamed wolves have a collar color
        if (state.isInvisible || state.isBaby || state.collarColor == null) return;

        submitNodeCollector.order(1).submitModel(
                this.getParentModel(),
                state,
                poseStack,
                RenderTypes.entityTranslucentEmissive(TAMED_EMISSIVE),
                15728880,
                LivingEntityRenderer.getOverlayCoords(state, 0f),
                state.outlineColor,
                (ModelFeatureRenderer.CrumblingOverlay) null
        );
    }
}
