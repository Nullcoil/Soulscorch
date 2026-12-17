package net.nullcoil.soulscorch.entity.client.companion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.nullcoil.soulscorch.Soulscorch;

@Environment(EnvType.CLIENT)
public class CerberusHeadModel extends EntityModel<EntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Soulscorch.id("cerberus_head"), "main");
    private static final Identifier TEXTURE = Soulscorch.id("textures/entity/soulwolf/cerberus_head.png");
    private static final Identifier EMISSIVE = Soulscorch.id("textures/entity/soulwolf/cerberus_head_emissive.png");

    public CerberusHeadModel(ModelPart root) {
        super(root);
    }

    // Vanilla's wolf head, centered on its own middle
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F)
                .texOffs(16, 14).addBox(-3.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F)
                .texOffs(16, 14).addBox(1.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F)
                .texOffs(0, 10).addBox(-1.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static void face(PoseStack poseStack, float yaw, float pitch) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
    }

    public void draw(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        submitNodeCollector.submitModel(this, state, poseStack, RenderTypes.entityTranslucent(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        submitNodeCollector.order(1).submitModel(this, state, poseStack, RenderTypes.entityTranslucentEmissive(EMISSIVE),
                15728880, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }
}
