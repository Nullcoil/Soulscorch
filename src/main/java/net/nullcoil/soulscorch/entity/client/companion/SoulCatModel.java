package net.nullcoil.soulscorch.entity.client.companion;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.CatRenderState;

@Environment(EnvType.CLIENT)
public class SoulCatModel extends AdultCatModel {
    public SoulCatModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(CatRenderState state) {
        super.setupAnim(state);
        if (state instanceof SoulCatRenderState soul && soul.shieldSpinning) this.shieldPose();
    }

    // curled-up pose from adult_feline.bbmodel
    private void shieldPose() {
        this.head.xRot = 1.3089969F;
        this.head.yRot = 0.0F;
        this.head.zRot = 0.0F;
        this.body.xRot = (float) Math.PI / 2.0F;
        this.tail1.xRot = 0.28914F;
        this.tail2.xRot = -0.6108652F;
        this.tail2.y = 22.2F;
        this.tail2.z = 10.0F;
        this.leftHindLeg.xRot = -0.7853982F;
        this.rightHindLeg.xRot = -0.9162979F;
        this.rightHindLeg.zRot = 0.0F;
        this.leftFrontLeg.xRot = -0.43633232F;
        this.rightFrontLeg.xRot = -0.47996554F;
        this.rightFrontLeg.zRot = 0.0F;
    }
}
