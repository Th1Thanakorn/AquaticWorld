package com.thana.aquaticworld.entity.model;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.client.SealRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SealModel extends EntityModel<SealRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "seal"), "main");
    private final ModelPart body;
    private final ModelPart head;

    private final ModelPart leftFrontFlipper;
    private final ModelPart rightFrontFlipper;

    private final ModelPart leftRearFlipper;
    private final ModelPart rightRearFlipper;

    public SealModel(ModelPart root) {
        super(root);

        body = root.getChild("body");
        head = root.getChild("head");

        leftFrontFlipper = root.getChild("left_front_flipper");
        rightFrontFlipper = root.getChild("right_front_flipper");

        leftRearFlipper = root.getChild("left_rear_flipper");
        rightRearFlipper = root.getChild("right_rear_flipper");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Main body
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -6, -10, 10, 7, 20), PartPose.offset(0, 22, 0));

        // Head
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-4, -4, -5, 8, 6, 7), PartPose.offset(0, 17, -9));

        // Muzzle
        head.addOrReplaceChild("muzzle", CubeListBuilder.create().texOffs(32, 28).addBox(-2, -2, -3, 4, 3, 3), PartPose.offset(0, -1, -4));

        // Front left flipper
        root.addOrReplaceChild("left_front_flipper", CubeListBuilder.create().texOffs(32, 0).addBox(-6, -0.5f, -2, 6, 1, 5), PartPose.offsetAndRotation(-4, 20, -3, 0, 0, -0.35f));

        // Front right flipper
        root.addOrReplaceChild("right_front_flipper", CubeListBuilder.create().texOffs(32, 10).addBox(0, -0.5f, -2, 6, 1, 5), PartPose.offsetAndRotation(4, 20, -3, 0, 0, 0.35f));

        // Rear left flipper
        root.addOrReplaceChild("left_rear_flipper", CubeListBuilder.create().texOffs(32, 18).addBox(-4, -0.5f, -1, 4, 1, 6), PartPose.offsetAndRotation(-1, 21, 7, 0, -0.25f, -0.15f));

        // Rear right flipper
        root.addOrReplaceChild("right_rear_flipper", CubeListBuilder.create().texOffs(32, 25).addBox(0, -0.5f, -1, 4, 1, 6), PartPose.offsetAndRotation(1, 21, 7, 0, 0.25f, 0.15f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SealRenderState state) {
        super.setupAnim(state);

        // Head rotation
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;

        float paddle = Mth.sin(state.ageInTicks * 0.45f) * 0.25f;

        if (state.isInWater) {
            // Swimming animation
            leftFrontFlipper.zRot = -0.35f - paddle;
            rightFrontFlipper.zRot = 0.35f + paddle;

            leftRearFlipper.yRot = -0.25f + paddle;
            rightRearFlipper.yRot = 0.25f - paddle;

            body.xRot = Mth.sin(state.ageInTicks * 0.15f) * 0.04f;

        } else {
            // Resting on land
            body.xRot = 0;

            leftFrontFlipper.zRot = -0.35f;
            rightFrontFlipper.zRot = 0.35f;

            leftRearFlipper.yRot = -0.25f;
            rightRearFlipper.yRot = 0.25f;
        }
    }
}