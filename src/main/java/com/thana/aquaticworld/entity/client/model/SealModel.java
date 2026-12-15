package com.thana.aquaticworld.entity.client.model;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.client.state.SealRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SealModel extends EntityModel<SealRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "seal"), "main");
    private final ModelPart body;
    private final ModelPart flippers;
    private final ModelPart leftfront;
    private final ModelPart rightfront;
    private final ModelPart back;
    private final ModelPart head;

    public SealModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.flippers = this.body.getChild("flippers");
        this.leftfront = this.flippers.getChild("leftfront");
        this.rightfront = this.flippers.getChild("rightfront");
        this.back = this.flippers.getChild("back");
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(34, 41).addBox(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(57, 71).addBox(-3.0F, -4.0F, 10.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition flippers = body.addOrReplaceChild("flippers", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition leftfront = flippers.addOrReplaceChild("leftfront", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_r1 = leftfront.addOrReplaceChild("left_r1", CubeListBuilder.create().texOffs(72, 66).addBox(-1.0F, -1.0F, -2.5F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -4.0F, -0.5F, 0.0F, 0.0F, 0.4363F));

        PartDefinition rightfront = flippers.addOrReplaceChild("rightfront", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_r1 = rightfront.addOrReplaceChild("right_r1", CubeListBuilder.create().texOffs(58, 81).addBox(-5.6578F, -0.0326F, -2.5F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -5.0F, -0.5F, 0.0F, 0.0F, -0.4363F));

        PartDefinition back = flippers.addOrReplaceChild("back", CubeListBuilder.create().texOffs(34, 64).addBox(-6.0F, -2.0F, 13.0F, 12.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition part2_r1 = back.addOrReplaceChild("part2_r1", CubeListBuilder.create().texOffs(39, 64).addBox(-6.0F, -1.0F, -1.0F, 12.0F, 0.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 20.0F, -0.2618F, 0.0F, 0.0F));

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 82).addBox(-2.0F, -1.0F, -4.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(33, 71).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 17.0F, -5.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }


    @Override
    public void setupAnim(SealRenderState state) {
        super.setupAnim(state);

        // Head rotation
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // Swimming animation
        float paddle = Mth.sin(state.ageInTicks * 0.45F) * 0.25F;

        if (state.isInWater) {
            leftfront.zRot = 0.4363F + paddle;
            rightfront.zRot = -0.4363F - paddle;
        } else {
            // Resting on land
            leftfront.zRot = 0.4363F;
            rightfront.zRot = -0.4363F;
        }
    }
}