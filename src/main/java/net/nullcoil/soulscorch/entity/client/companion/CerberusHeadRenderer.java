package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.entity.projectile.CerberusHeadProjectile;

@Environment(EnvType.CLIENT)
public class CerberusHeadRenderer extends EntityRenderer<CerberusHeadProjectile, CerberusHeadRenderState> {
    private final CerberusHeadModel model;

    public CerberusHeadRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CerberusHeadModel(context.bakeLayer(CerberusHeadModel.LAYER));
    }

    @Override
    public CerberusHeadRenderState createRenderState() {
        return new CerberusHeadRenderState();
    }

    @Override
    public void extractRenderState(CerberusHeadProjectile entity, CerberusHeadRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 motion = entity.getDeltaMovement();
        state.yaw = (float) (Mth.atan2(-motion.x, motion.z) * Mth.RAD_TO_DEG);
        state.pitch = (float) (-Mth.atan2(motion.y, motion.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    @Override
    public void submit(CerberusHeadRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0, state.boundingBoxHeight / 2.0, 0.0);
        CerberusHeadModel.face(poseStack, state.yaw, state.pitch);
        submitNodeCollector.submitModel(this.model, state, poseStack,
                RenderTypes.entityTranslucent(CerberusHeadModel.TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
