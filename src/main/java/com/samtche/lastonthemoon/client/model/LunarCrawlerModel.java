package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.LunarCrawlerEntity;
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
 * 3D hierarchical model for the Lunar Crawler with grounded 8-leg spider kinematics,
 * animated hip + knee joints, pedipalps, fanged mandibles, and glowing dorsal crystals.
 */
public class LunarCrawlerModel<T extends LunarCrawlerEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "lunar_crawler"), "main");

    private static final float BASE_YAW_FRONT = 0.62F;
    private static final float BASE_YAW_MID_FRONT = 0.22F;
    private static final float BASE_YAW_MID_BACK = -0.22F;
    private static final float BASE_YAW_BACK = -0.62F;
    private static final float HIP_BASE_Z = 0.45F;
    private static final float KNEE_BASE_Z = 0.60F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftMandible;
    private final ModelPart rightMandible;
    private final ModelPart[] leftLegs = new ModelPart[4];
    private final ModelPart[] leftKnees = new ModelPart[4];
    private final ModelPart[] rightLegs = new ModelPart[4];
    private final ModelPart[] rightKnees = new ModelPart[4];

    public LunarCrawlerModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftMandible = this.head.getChild("left_mandible");
        this.rightMandible = this.head.getChild("right_mandible");

        String[] leftNames = {"left_front_leg", "left_mid_front_leg", "left_mid_back_leg", "left_back_leg"};
        String[] rightNames = {"right_front_leg", "right_mid_front_leg", "right_mid_back_leg", "right_back_leg"};
        for (int i = 0; i < 4; i++) {
            this.leftLegs[i] = this.root.getChild(leftNames[i]);
            this.leftKnees[i] = this.leftLegs[i].getChild("lower");
            this.rightLegs[i] = this.root.getChild(rightNames[i]);
            this.rightKnees[i] = this.rightLegs[i].getChild("lower");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();

        PartDefinition root = partRoot.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Body positioned closer to the ground so the crawler never looks like it is floating
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        // Wide armored abdomen
        PartDefinition abdomen = body.addOrReplaceChild("abdomen",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, -10.0F, -1.0F, 14.0F, 10.0F, 14.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.05F, 0.0F, 0.0F));

        // Raised dorsal carapace ridge with crimson corruption
        abdomen.addOrReplaceChild("carapace_ridge",
                CubeListBuilder.create()
                        .texOffs(56, 0)
                        .addBox(-5.0F, -12.0F, 0.0F, 10.0F, 2.5F, 12.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // 8 Dorsal Crystal Spires (Cyan + Crimson Red + Violet)
        abdomen.addOrReplaceChild("crystal_cyan_main_l",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(-3.5F, -11.0F, 4.0F, 0.14F, 0.25F, -0.38F));

        abdomen.addOrReplaceChild("crystal_cyan_main_r",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, -8.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(3.5F, -11.0F, 5.5F, -0.15F, -0.20F, 0.40F));

        abdomen.addOrReplaceChild("crystal_red_center",
                CubeListBuilder.create().texOffs(12, 42).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -11.5F, 2.5F, 0.22F, 0.10F, 0.08F));

        abdomen.addOrReplaceChild("crystal_red_back_l",
                CubeListBuilder.create().texOffs(12, 42).addBox(-1.5F, -6.5F, -1.5F, 3.0F, 6.5F, 3.0F),
                PartPose.offsetAndRotation(-2.5F, -10.5F, 9.5F, -0.35F, -0.18F, -0.30F));

        abdomen.addOrReplaceChild("crystal_cyan_back_r",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(2.5F, -10.5F, 9.5F, -0.30F, 0.22F, 0.30F));

        abdomen.addOrReplaceChild("crystal_purple_mid",
                CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.5F, -11.5F, 7.0F, -0.10F, 0.40F, -0.12F));

        abdomen.addOrReplaceChild("crystal_red_side_l",
                CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 4.5F, 2.0F),
                PartPose.offsetAndRotation(-5.5F, -8.5F, 6.5F, 0.05F, 0.10F, -0.68F));

        abdomen.addOrReplaceChild("crystal_red_side_r",
                CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 4.5F, 2.0F),
                PartPose.offsetAndRotation(5.5F, -8.5F, 3.5F, -0.05F, -0.10F, 0.68F));

        // Thorax
        body.addOrReplaceChild("thorax",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .addBox(-5.0F, -8.0F, -8.0F, 10.0F, 8.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Head + Mandibles + Fangs + Pedipalps
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(34, 24)
                        .addBox(-4.0F, -4.0F, -7.0F, 8.0F, 7.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -3.0F, -8.0F));

        PartDefinition leftMandible = head.addOrReplaceChild("left_mandible",
                CubeListBuilder.create()
                        .texOffs(64, 24)
                        .addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.5F, 2.2F, -6.0F, 0.22F, 0.28F, 0.0F));

        leftMandible.addOrReplaceChild("left_fang",
                CubeListBuilder.create().texOffs(78, 24).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -4.5F));

        PartDefinition rightMandible = head.addOrReplaceChild("right_mandible",
                CubeListBuilder.create()
                        .texOffs(64, 24)
                        .addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.5F, 2.2F, -6.0F, 0.22F, -0.28F, 0.0F));

        rightMandible.addOrReplaceChild("right_fang",
                CubeListBuilder.create().texOffs(78, 24).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -4.5F));

        // 8 Grounded Jointed Spider Legs (tibia length 15 reaches y = 0.0F cleanly)
        addSpiderLeg(root, "left_front_leg", 5.0F, -11.0F, -6.0F, true, BASE_YAW_FRONT);
        addSpiderLeg(root, "left_mid_front_leg", 5.0F, -11.0F, -2.0F, true, BASE_YAW_MID_FRONT);
        addSpiderLeg(root, "left_mid_back_leg", 5.0F, -11.0F, 2.0F, true, BASE_YAW_MID_BACK);
        addSpiderLeg(root, "left_back_leg", 5.0F, -11.0F, 6.0F, true, BASE_YAW_BACK);

        addSpiderLeg(root, "right_front_leg", -5.0F, -11.0F, -6.0F, false, -BASE_YAW_FRONT);
        addSpiderLeg(root, "right_mid_front_leg", -5.0F, -11.0F, -2.0F, false, -BASE_YAW_MID_FRONT);
        addSpiderLeg(root, "right_mid_back_leg", -5.0F, -11.0F, 2.0F, false, -BASE_YAW_MID_BACK);
        addSpiderLeg(root, "right_back_leg", -5.0F, -11.0F, 6.0F, false, -BASE_YAW_BACK);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addSpiderLeg(PartDefinition root, String name, float x, float y, float z,
                                     boolean isLeft, float yawOffset) {
        float dir = isLeft ? 1.0F : -1.0F;
        PartDefinition upper = root.addOrReplaceChild(name,
                CubeListBuilder.create()
                        .texOffs(36, 42)
                        .addBox(isLeft ? 0.0F : -9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(x, y, z, 0.0F, yawOffset, isLeft ? -HIP_BASE_Z : HIP_BASE_Z));

        upper.addOrReplaceChild("lower",
                CubeListBuilder.create()
                        .texOffs(36, 48)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(dir * 8.5F, -0.5F, 0.0F, 0.0F, 0.0F, isLeft ? KNEE_BASE_Z : -KNEE_BASE_Z));
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.65F;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.65F;

        float bite = Mth.sin(ageInTicks * 0.16F) * 0.09F;
        this.leftMandible.yRot = 0.28F + bite;
        this.rightMandible.yRot = -0.28F - bite;

        // Subtle body bob while walking + breathing while idle
        float walkBob = Math.abs(Mth.sin(limbSwing * 0.6662F * 2.0F)) * 0.85F * limbSwingAmount;
        float idleBreath = Mth.sin(ageInTicks * 0.08F) * 0.25F;
        this.body.y = -6.0F - walkBob + idleBreath;

        // Pronounced 8-leg alternating spider gait (both hip AND knee joints move!)
        float[] leftBaseYaw = {BASE_YAW_FRONT, BASE_YAW_MID_FRONT, BASE_YAW_MID_BACK, BASE_YAW_BACK};
        float[] phaseOffsets = {0.0F, Mth.PI, Mth.PI * 0.5F, Mth.PI * 1.5F};

        for (int i = 0; i < 4; i++) {
            float phase = limbSwing * 0.75F + phaseOffsets[i];
            float swing = Mth.cos(phase) * 0.52F * limbSwingAmount;
            float lift = Math.max(0.0F, Mth.sin(phase)) * 0.45F * limbSwingAmount;
            float kneeFlex = Math.max(0.0F, Mth.sin(phase)) * 0.35F * limbSwingAmount;

            // Left leg i
            this.leftLegs[i].yRot = leftBaseYaw[i] + swing;
            this.leftLegs[i].zRot = -HIP_BASE_Z - lift;
            this.leftKnees[i].zRot = KNEE_BASE_Z + kneeFlex;

            // Right leg i (opposite phase for authentic tripod/tetrapod arachnid gait)
            float oppPhase = phase + Mth.PI;
            float oppSwing = Mth.cos(oppPhase) * 0.52F * limbSwingAmount;
            float oppLift = Math.max(0.0F, Mth.sin(oppPhase)) * 0.45F * limbSwingAmount;
            float oppKneeFlex = Math.max(0.0F, Mth.sin(oppPhase)) * 0.35F * limbSwingAmount;

            this.rightLegs[i].yRot = -leftBaseYaw[i] - oppSwing;
            this.rightLegs[i].zRot = HIP_BASE_Z + oppLift;
            this.rightKnees[i].zRot = -KNEE_BASE_Z - oppKneeFlex;
        }
    }
}
