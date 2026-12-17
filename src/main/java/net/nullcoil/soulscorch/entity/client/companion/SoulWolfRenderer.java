package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.BabyWolfModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.nullcoil.soulscorch.entity.ai.SoulborneWolf;
import org.jspecify.annotations.NonNull;

public class SoulWolfRenderer extends AgeableMobRenderer<SoulborneWolf, WolfRenderState, WolfModel> {
    private static final double FIRST_PERSON_HEIGHT = 1.0;
    private static final double THIRD_PERSON_HEIGHT = 0.1;

    private final CerberusHeadModel headModel;

    public SoulWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new AdultWolfModel(context.bakeLayer(ModelLayers.WOLF)), new BabyWolfModel(context.bakeLayer(ModelLayers.WOLF_BABY)), .4f);

        this.addLayer(new WolfCollarLayer(this));
        this.headModel = new CerberusHeadModel(context.bakeLayer(CerberusHeadModel.LAYER));
    }

    @Override
    public @NonNull Identifier getTextureLocation(WolfRenderState state) {
        return state.texture;
    }

    @Override
    public WolfRenderState createRenderState() {
        return new SoulWolfRenderState();
    }

    @Override
    public void extractRenderState(SoulborneWolf entity, WolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isAngry = entity.isAngry();
        state.isSitting = entity.isInSittingPose();
        state.tailAngle = entity.getTailAngle();
        state.headRollAngle = entity.getHeadRollAngle(partialTick);
        state.shakeAnim = entity.getShakeAnim(partialTick);
        state.texture = entity.getTexture();
        state.wetShade = entity.getWetShade(partialTick);
        state.collarColor = entity.isTame() ? entity.getCollarColor() : null;
        state.bodyArmorItem = entity.getBodyArmorItem().copy();
        if (state instanceof SoulWolfRenderState soulState) extractHead(entity, soulState, partialTick);
    }

    private static void extractHead(SoulborneWolf entity, SoulWolfRenderState state, float partialTick) {
        state.isHead = entity.isCerberusHead();
        state.headVisible = false;
        if (!state.isHead || entity.isHeadGone()) return;

        // Higher up for the owner in first person, to keep their view clear
        Minecraft minecraft = Minecraft.getInstance();
        boolean firstPerson = minecraft.options.getCameraType().isFirstPerson()
                && minecraft.getCameraEntity() != null && minecraft.getCameraEntity() == entity.getOwner();
        SoulborneWolf.HeadPose pose = entity.getHeadPose(partialTick, firstPerson ? FIRST_PERSON_HEIGHT : THIRD_PERSON_HEIGHT);
        if (pose == null) return;

        state.headVisible = true;
        state.headOffset = pose.pos().subtract(state.x, state.y, state.z);
        state.headYaw = pose.yaw();
        state.headPitch = pose.pitch();
    }

    @Override
    public void submit(WolfRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState camera) {
        if (!(state instanceof SoulWolfRenderState soulState) || !soulState.isHead) {
            super.submit(state, poseStack, submitNodeCollector, camera);
            return;
        }
        if (!soulState.headVisible) return;

        poseStack.pushPose();
        poseStack.translate(soulState.headOffset.x, soulState.headOffset.y, soulState.headOffset.z);
        CerberusHeadModel.face(poseStack, soulState.headYaw, soulState.headPitch);
        submitNodeCollector.submitModel(this.headModel, soulState, poseStack,
                RenderTypes.entityTranslucent(CerberusHeadModel.TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
    }

    // A head is drawn away from where its wolf really is
    @Override
    public boolean shouldRender(SoulborneWolf entity, Frustum frustum, double camX, double camY, double camZ) {
        return entity.isCerberusHead() || super.shouldRender(entity, frustum, camX, camY, camZ);
    }

    @Override
    protected float getShadowRadius(WolfRenderState state) {
        return state instanceof SoulWolfRenderState soulState && soulState.isHead ? 0.0F : super.getShadowRadius(state);
    }
}
