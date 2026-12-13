package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Detailed 3D raised armor model for the Tier 1 EVA Suit:
 * rounded stepped astronaut helmet with open visor frame (glass rendered by EvaHelmetVisorLayer),
 * stepped shoulder pauldrons, backpack with dynamically visible blue O2 tanks,
 * waist pouches, knee pads, thigh pocket, and chunky lunar boot toe boxes.
 */
public class BasicEvaArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_1 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_1"), "main");
    public static final ModelLayerLocation LAYER_2 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_2"), "main");

    private final ModelPart o2TankLeft;
    private final ModelPart o2TankRight;

    public BasicEvaArmorModel(ModelPart root, boolean isLayer1) {
        super(root);
        if (isLayer1) {
            ModelPart body = root.getChild("body");
            this.o2TankLeft = body.getChild("o2_tank_left");
            this.o2TankRight = body.getChild("o2_tank_right");
        } else {
            this.o2TankLeft = null;
            this.o2TankRight = null;
        }
    }

    public void setHasOxygenTank(boolean hasTank) {
        if (o2TankLeft != null) {
            o2TankLeft.visible = hasTank;
        }
        if (o2TankRight != null) {
            o2TankRight.visible = hasTank;
        }
    }

    public static LayerDefinition createLayer1() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(0.55F), 0.0F);
        PartDefinition root = mesh.getRoot();

        // Rounded stepped helmet + open visor bezel + ear comms pods
        PartDefinition head = root.getChild("head");
        head.addOrReplaceChild("helmet_crown",
                CubeListBuilder.create()
                        .texOffs(40, 96)
                        .addBox(-3.6F, -9.4F, -3.6F, 7.2F, 1.0F, 7.2F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_side_l",
                CubeListBuilder.create()
                        .texOffs(40, 96)
                        .addBox(4.3F, -7.2F, -3.2F, 0.8F, 5.4F, 6.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("helmet_side_r",
                CubeListBuilder.create()
                        .texOffs(40, 96)
                        .addBox(-5.1F, -7.2F, -3.2F, 0.8F, 5.4F, 6.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_rim_top",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-4.2F, -7.1F, -5.5F, 8.4F, 1.2F, 1.3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_rim_bot",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-4.2F, -1.9F, -5.5F, 8.4F, 1.2F, 1.3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_rim_l",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(3.1F, -5.9F, -5.5F, 1.1F, 4.0F, 1.3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_rim_r",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-4.2F, -5.9F, -5.5F, 1.1F, 4.0F, 1.3F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("comm_left",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(4.6F, -5.2F, -1.5F, 1.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("comm_right",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-5.6F, -5.2F, -1.5F, 1.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Chestplate: modular backpack + dynamic blue O2 tanks + front waist pouches
        PartDefinition body = root.getChild("body");
        body.addOrReplaceChild("backpack",
                CubeListBuilder.create()
                        .texOffs(0, 64)
                        .addBox(-4.0F, 0.5F, 2.5F, 8.0F, 10.0F, 5.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        body.addOrReplaceChild("o2_tank_left",
                CubeListBuilder.create()
                        .texOffs(52, 64)
                        .addBox(3.6F, 1.5F, 3.4F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        body.addOrReplaceChild("o2_tank_right",
                CubeListBuilder.create()
                        .texOffs(52, 64)
                        .addBox(-5.6F, 1.5F, 3.4F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        body.addOrReplaceChild("pouch_left",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(1.1F, 9.0F, -3.3F, 2.6F, 2.4F, 1.2F, CubeDeformation.NONE),
                PartPose.ZERO);
        body.addOrReplaceChild("pouch_right",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-3.7F, 9.0F, -3.3F, 2.6F, 2.4F, 1.2F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Arms: stepped white+dark-trim shoulder pauldrons
        PartDefinition rightArm = root.getChild("right_arm");
        rightArm.addOrReplaceChild("right_shoulder",
                CubeListBuilder.create()
                        .texOffs(40, 96)
                        .addBox(-3.9F, -2.7F, -2.6F, 5.2F, 3.8F, 5.2F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftArm = root.getChild("left_arm");
        leftArm.addOrReplaceChild("left_shoulder",
                CubeListBuilder.create()
                        .texOffs(40, 96)
                        .addBox(-1.3F, -2.7F, -2.6F, 5.2F, 3.8F, 5.2F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Boots: chunky lunar boot toe boxes
        PartDefinition rightLeg = root.getChild("right_leg");
        rightLeg.addOrReplaceChild("right_boot_toe",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-2.4F, 9.5F, -3.5F, 4.8F, 2.7F, 6.1F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftLeg = root.getChild("left_leg");
        leftLeg.addOrReplaceChild("left_boot_toe",
                CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-2.4F, 9.5F, -3.5F, 4.8F, 2.7F, 6.1F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createLayer2() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(0.45F), 0.0F);
        PartDefinition root = mesh.getRoot();

        PartDefinition rightLeg = root.getChild("right_leg");
        rightLeg.addOrReplaceChild("right_knee_pad",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-1.8F, 4.4F, -2.9F, 3.6F, 2.6F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftLeg = root.getChild("left_leg");
        leftLeg.addOrReplaceChild("left_knee_pad",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-1.8F, 4.4F, -2.9F, 3.6F, 2.6F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        leftLeg.addOrReplaceChild("left_thigh_pocket",
                CubeListBuilder.create()
                        .texOffs(10, 32)
                        .addBox(2.2F, 1.5F, -1.5F, 1.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }
}
