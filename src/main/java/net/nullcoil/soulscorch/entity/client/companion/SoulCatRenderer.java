package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.model.animal.feline.BabyCatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.nullcoil.soulscorch.Soulscorch;
import net.nullcoil.soulscorch.entity.ai.SoulborneCat;

public class SoulCatRenderer extends AgeableMobRenderer<SoulborneCat, CatRenderState, AbstractFelineModel<CatRenderState>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulcat/midnight.png");
    private static final Identifier BABY =
            Identifier.fromNamespaceAndPath(Soulscorch.MOD_ID, "textures/entity/soulcat/soulkitten.png");
    private static final float SPIN_PIVOT_Y = 7.0F / 16.0F;

    public SoulCatRenderer(EntityRendererProvider.Context context) {
        super(context, new SoulCatModel(context.bakeLayer(ModelLayers.CAT)), new BabyCatModel(context.bakeLayer(ModelLayers.CAT_BABY)), .4f);
        this.addLayer(new CatCollarLayer(this, context.getModelSet()));
        this.addLayer(new SoulCatEmissiveLayer(this));
    }

    @Override
    public Identifier getTextureLocation(CatRenderState state) {
        return state.isBaby ? BABY : TEXTURE;
    }

    @Override
    public CatRenderState createRenderState() {
        return new SoulCatRenderState();
    }

    @Override
    public void extractRenderState(final SoulborneCat entity, final CatRenderState state, final float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.texture = entity.getVariant().value().assetInfo(state.isBaby).texturePath();
        state.isCrouching = entity.isCrouching();
        state.isSprinting = entity.isSprinting();
        state.isSitting = entity.isInSittingPose();
        state.lieDownAmount = entity.getLieDownAmount(partialTicks);
        state.lieDownAmountTail = entity.getLieDownAmountTail(partialTicks);
        state.relaxStateOneAmount = entity.getRelaxStateOneAmount(partialTicks);
        state.isLyingOnTopOfSleepingPlayer = entity.isLyingOnTopOfSleepingPlayer();
        state.collarColor = entity.isTame() ? entity.getCollarColor() : null;
        if (state instanceof SoulCatRenderState soul) {
            float spin = entity.getShieldSpin(partialTicks);
            soul.shieldSpinning = spin >= 0.0F && !state.isBaby;
            soul.shieldSpin = Math.max(spin, 0.0F);
        }
    }

    protected void setupRotations(final CatRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (state instanceof SoulCatRenderState soul && soul.shieldSpinning) {
            // front flip around the middle of the body
            poseStack.translate(0.0F, SPIN_PIVOT_Y, 0.0F);
            poseStack.mulPose(Axis.XN.rotationDegrees(soul.shieldSpin));
            poseStack.translate(0.0F, -SPIN_PIVOT_Y, 0.0F);
        }
        float lieDownAmount = state.lieDownAmount;
        if (lieDownAmount > 0.0F) {
            poseStack.translate(0.4F * lieDownAmount, 0.15F * lieDownAmount, 0.1F * lieDownAmount);
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.rotLerp(lieDownAmount, 0.0F, 90.0F)));
            if (state.isLyingOnTopOfSleepingPlayer) {
                poseStack.translate(0.15F * lieDownAmount, 0.0F, 0.0F);
            }
        }
    }

}
