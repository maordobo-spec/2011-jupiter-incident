package com.maordobo.jupiterincident;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class KeyHuskModel extends HierarchicalModel<KeyHusk> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(JupiterIncidentMod.MOD_ID, "key_husk"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public KeyHuskModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -8.0F, -3.0F, 12.0F, 3.0F, 6.0F)
                        .texOffs(0, 0).addBox(-6.0F, 1.0F, -3.0F, 12.0F, 3.0F, 6.0F)
                        .texOffs(0, 0).addBox(-6.0F, -5.0F, -3.0F, 3.0F, 6.0F, 6.0F)
                        .texOffs(0, 0).addBox(3.0F, -5.0F, -3.0F, 3.0F, 6.0F, 6.0F),
                PartPose.ZERO
        );
        head.addOrReplaceChild(
                "left_eye",
                CubeListBuilder.create().texOffs(0, 40).addBox(-2.2F, -4.0F, -3.8F, 1.5F, 1.5F, 0.6F),
                PartPose.ZERO
        );
        head.addOrReplaceChild(
                "right_eye",
                CubeListBuilder.create().texOffs(0, 40).addBox(0.7F, -4.0F, -3.8F, 1.5F, 1.5F, 0.6F),
                PartPose.ZERO
        );
        head.addOrReplaceChild(
                "left_eye_glint",
                CubeListBuilder.create().texOffs(4, 40).addBox(-2.0F, -3.9F, -4.0F, 0.5F, 0.5F, 0.2F),
                PartPose.ZERO
        );
        head.addOrReplaceChild(
                "right_eye_glint",
                CubeListBuilder.create().texOffs(4, 40).addBox(0.9F, -3.9F, -4.0F, 0.5F, 0.5F, 0.2F),
                PartPose.ZERO
        );
        head.addOrReplaceChild(
                "mouth",
                CubeListBuilder.create().texOffs(8, 40).addBox(-2.0F, -0.7F, -3.8F, 4.0F, 1.0F, 0.6F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "shaft",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 12.0F, 4.0F)
                        .texOffs(40, 0).addBox(1.0F, 7.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                        .texOffs(40, 0).addBox(1.0F, 11.0F, -2.0F, 3.0F, 2.0F, 4.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create().texOffs(0, 20).addBox(-9.0F, 3.0F, -1.5F, 7.0F, 2.0F, 3.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create().texOffs(0, 20).addBox(2.0F, 3.0F, -1.5F, 7.0F, 2.0F, 3.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create().texOffs(20, 20).addBox(-3.0F, 13.0F, -1.5F, 2.0F, 11.0F, 3.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create().texOffs(20, 20).addBox(1.0F, 13.0F, -1.5F, 2.0F, 11.0F, 3.0F),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(
            KeyHusk entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 2.0F * limbSwingAmount * 0.5F;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    }
}
