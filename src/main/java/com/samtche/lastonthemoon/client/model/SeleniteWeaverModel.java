package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.SeleniteWeaverEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 64x64 voxel model for Selenite Weaver with 8 two-segment articulated legs,
 * 6 glowing eyes, crystal fangs, and selenite crystal spikes on the abdomen.
 */
public class SeleniteWeaverModel<T extends SeleniteWeaverEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "selenite_weaver"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart abdomen;
    private final ModelPart[] leftLegs = new ModelPart[4];
    private final ModelPart[] rightLegs = new ModelPart[4];

    public SeleniteWeaverModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.head = body.getChild("head");
        this.abdomen = body.getChild("abdomen");
        for (int i = 0; i < 4; i++) {
            this.leftLegs[i] = body.getChild("leg_left_" + i);
            this.rightLegs[i] = body.getChild("leg_right_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 17.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 0)
                        .addBox(-3.0F, -2.5F, -5.0F, 6.0F, 4.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.2F, -3.0F));

        head.addOrReplaceChild("fang_left",
                CubeListBuilder.create()
                        .texOffs(26, 10)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.6F, 1.0F, -4.6F, -0.25F, 0.0F, 0.1F));

        head.addOrReplaceChild("fang_right",
                CubeListBuilder.create()
                        .texOffs(26, 10).mirror()
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.6F, 1.0F, -4.6F, -0.25F, 0.0F, -0.1F));

        PartDefinition abdomen = body.addOrReplaceChild("abdomen",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .addBox(-4.0F, -3.5F, 0.0F, 8.0F, 7.0F, 9.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -0.6F, 3.0F, 0.12F, 0.0F, 0.0F));

        // Crystal cluster spikes on abdomen
        abdomen.addOrReplaceChild("crystal_main",
                CubeListBuilder.create().texOffs(34, 14).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 4.5F, -0.25F, 0.2F, 0.0F));
        abdomen.addOrReplaceChild("crystal_left",
                CubeListBuilder.create().texOffs(34, 14).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(2.5F, -2.5F, 3.5F, -0.2F, 0.0F, 0.38F));
        abdomen.addOrReplaceChild("crystal_right",
                CubeListBuilder.create().texOffs(34, 14).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-2.5F, -2.5F, 3.5F, -0.2F, 0.0F, -0.38F));
        abdomen.addOrReplaceChild("crystal_back",
                CubeListBuilder.create().texOffs(34, 14).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -1.8F, 7.5F, -0.65F, 0.0F, 0.0F));

        // 8 two-segment articulated legs (upper femur + lower tibia reaching Y=24 ground)
        float[] legZ = {-2.2F, -0.7F, 0.8F, 2.3F};
        float[] legYaw = {0.55F, 0.18F, -0.18F, -0.55F};

        for (int i = 0; i < 4; i++) {
            PartDefinition lUpper = body.addOrReplaceChild("leg_left_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 32)
                            .addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(2.5F, 0.5F, legZ[i], 0.0F, legYaw[i], -0.28F));
            lUpper.addOrReplaceChild("lower",
                    CubeListBuilder.create()
                            .texOffs(10, 32)
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(5.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12F));

            PartDefinition rUpper = body.addOrReplaceChild("leg_right_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 32).mirror()
                            .addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(-2.5F, 0.5F, legZ[i], 0.0F, -legYaw[i], 0.28F));
            rUpper.addOrReplaceChild("lower",
                    CubeListBuilder.create()
                            .texOffs(10, 32).mirror()
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(-5.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.12F));
        }

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6F;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
        this.abdomen.xRot = 0.12F + Mth.sin(ageInTicks * 0.12F) * 0.04F;

        float[] baseYaw = {0.55F, 0.18F, -0.18F, -0.55F};
        for (int i = 0; i < 4; i++) {
            float phase = (i % 2 == 0) ? 0.0F : Mth.PI;
            float swingY = Mth.cos(limbSwing * 0.9F + phase + i * 0.45F) * 0.35F * limbSwingAmount;
            float liftZ = Math.abs(Mth.sin(limbSwing * 0.9F + phase + i * 0.45F)) * 0.22F * limbSwingAmount;

            this.leftLegs[i].yRot = baseYaw[i] + swingY;
            this.leftLegs[i].zRot = -0.28F - liftZ;

            this.rightLegs[i].yRot = -baseYaw[i] - swingY;
            this.rightLegs[i].zRot = 0.28F + liftZ;
        }
    }
}
