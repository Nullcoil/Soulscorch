package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.nullcoil.soulscorch.Soulscorch;

@Environment(EnvType.CLIENT)
public class SoulCatEmissiveLayer extends RenderLayer<CatRenderState, AbstractFelineModel<CatRenderState>> {
    private static final Identifier EMISSIVE = Soulscorch.id("textures/entity/soulcat/midnight_emissive.png");
    private static final Identifier BABY_EMISSIVE = Soulscorch.id("textures/entity/soulcat/soulkitten_emissive.png");

    public SoulCatEmissiveLayer(RenderLayerParent<CatRenderState, AbstractFelineModel<CatRenderState>> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       CatRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;

        Identifier texture = state.isBaby ? BABY_EMISSIVE : EMISSIVE;
        submitNodeCollector.order(1).submitModel(
                this.getParentModel(),
                state,
                poseStack,
                RenderTypes.entityTranslucentEmissive(texture),
                15728880,
                LivingEntityRenderer.getOverlayCoords(state, 0f),
                state.outlineColor,
                (ModelFeatureRenderer.CrumblingOverlay) null
        );
    }
}
