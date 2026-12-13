package com.samtche.lastonthemoon.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * 3D EVA Space Suit (Brasil v3) armor model built directly from {@code traje_espacial_eva_brasil_v3.bbmodel}
 * with per-face UVs on a 256x256 texture atlas and dynamic O2 tank visibility.
 */
public class BasicEvaArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_1 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_1"), "main");
    public static final ModelLayerLocation LAYER_2 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_2"), "main");

    private static final float TEX_SIZE = 256.0F;

    private final ModelPart o2TankLeft;
    private final ModelPart o2TankRight;

    public BasicEvaArmorModel(boolean isLayer1) {
        super(buildRoot(isLayer1));
        if (isLayer1) {
            ModelPart body = this.body;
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
        return LayerDefinition.create(HumanoidModel.createMesh(net.minecraft.client.model.geom.builders.CubeDeformation.NONE, 0.0F), 256, 256);
    }

    public static LayerDefinition createLayer2() {
        return LayerDefinition.create(new MeshDefinition(), 256, 256);
    }

    private static ModelPart part(List<ModelPart.Cube> cubes, PartPose pose, Map<String, ModelPart> children) {
        ModelPart p = new ModelPart(cubes, children);
        p.setInitialPose(pose);
        p.loadPose(pose);
        return p;
    }

    private static ModelPart buildRoot(boolean isLayer1) {
        if (!isLayer1) {
            // Layer 2: Leggings (suit legs, thigh pouch/canister, knee pads)
            ModelPart head = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart hat = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart body = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart rightArm = part(List.of(), PartPose.offset(-5.0F, 2.0F, 0.0F), Map.of());
            ModelPart leftArm = part(List.of(), PartPose.offset(5.0F, 2.0F, 0.0F), Map.of());

            ModelPart rightLeg = part(List.of(
                    // r_leg_suit
                    cube(-2.1F, 0.0F, -2.1F, 2.0F, 9.8F, 2.1F, 175F, 129F, 183F, 149F, 193F, 129F, 201F, 149F, 184F, 129F, 192F, 149F, 202F, 129F, 210F, 149F, 211F, 129F, 219F, 137F, 220F, 129F, 228F, 137F),
                    // r_thigh_pouch
                    cube(-2.65F, 1.6F, -1.4F, -2.05F, 4.8F, 1.4F, 229F, 129F, 233F, 135F, 239F, 129F, 245F, 135F, 234F, 129F, 238F, 135F, 246F, 129F, 252F, 135F, 0F, 150F, 4F, 156F, 5F, 150F, 9F, 156F),
                    // r_knee_pad
                    cube(-2.25F, 4.7F, -2.5F, 2.1F, 6.8F, -2.0F, 10F, 150F, 19F, 154F, 30F, 150F, 34F, 154F, 20F, 150F, 29F, 154F, 35F, 150F, 39F, 154F, 40F, 150F, 49F, 154F, 50F, 150F, 59F, 154F)
            ), PartPose.offset(-1.9F, 12.0F, 0.0F), Map.of());

            ModelPart leftLeg = part(List.of(
                    // l_leg_suit
                    cube(-2.0F, 0.0F, -2.1F, 2.1F, 9.8F, 2.1F, 0F, 162F, 8F, 182F, 18F, 162F, 26F, 182F, 9F, 162F, 17F, 182F, 27F, 162F, 35F, 182F, 36F, 162F, 44F, 170F, 45F, 162F, 53F, 170F),
                    // l_thigh_canister
                    cube(2.05F, 1.6F, -1.2F, 2.65F, 4.8F, 1.2F, 54F, 162F, 58F, 168F, 64F, 162F, 69F, 168F, 59F, 162F, 63F, 168F, 70F, 162F, 75F, 168F, 76F, 162F, 80F, 167F, 81F, 162F, 85F, 167F),
                    // l_knee_pad
                    cube(-2.1F, 4.7F, -2.5F, 2.25F, 6.8F, -2.0F, 86F, 162F, 95F, 166F, 106F, 162F, 110F, 166F, 96F, 162F, 105F, 166F, 111F, 162F, 115F, 166F, 116F, 162F, 125F, 166F, 126F, 162F, 135F, 166F)
            ), PartPose.offset(1.9F, 12.0F, 0.0F), Map.of());

            return part(List.of(), PartPose.ZERO, Map.of(
                    "head", head,
                    "hat", hat,
                    "body", body,
                    "right_arm", rightArm,
                    "left_arm", leftArm,
                    "right_leg", rightLeg,
                    "left_leg", leftLeg
            ));
        }

        // Layer 1: Helmet, Chestplate (Torso + PLSS Backpack + Arms), and Boots
        ModelPart head = part(List.of(
                // helmet_shell
                cube(-4.4F, -8.5F, -4.4F, 4.4F, -0.1F, 4.4F, 0F, 0F, 18F, 17F, 38F, 0F, 56F, 17F, 19F, 0F, 37F, 17F, 57F, 0F, 75F, 17F, 76F, 0F, 94F, 18F, 95F, 0F, 113F, 18F),
                // helmet_gold_visor
                cube(-4.5F, -6.5F, -4.85F, 4.5F, -1.6F, -4.35F, 114F, 0F, 128F, 10F, 144F, 0F, 148F, 10F, 129F, 0F, 143F, 10F, 149F, 0F, 153F, 10F, 154F, 0F, 168F, 4F, 169F, 0F, 183F, 4F),
                // helmet_visor_brow
                cube(-3.9F, -7.4F, -5.0F, 3.9F, -6.5F, -4.1F, 184F, 0F, 200F, 4F, 218F, 0F, 222F, 4F, 201F, 0F, 217F, 4F, 223F, 0F, 227F, 4F, 228F, 0F, 244F, 4F, 0F, 19F, 16F, 23F),
                // helmet_chin_guard
                cube(-3.8F, -1.6F, -4.95F, 3.8F, -0.2F, -4.0F, 17F, 19F, 32F, 23F, 49F, 19F, 53F, 23F, 33F, 19F, 48F, 23F, 54F, 19F, 58F, 23F, 59F, 19F, 74F, 23F, 75F, 19F, 90F, 23F),
                // helmet_comm_right
                cube(-4.9F, -5.8F, -1.5F, -4.35F, -2.5F, 1.5F, 91F, 19F, 95F, 26F, 101F, 19F, 107F, 26F, 96F, 19F, 100F, 26F, 108F, 19F, 114F, 26F, 115F, 19F, 119F, 25F, 120F, 19F, 124F, 25F),
                // helmet_comm_left
                cube(4.35F, -5.8F, -1.5F, 4.9F, -2.5F, 1.5F, 125F, 19F, 129F, 26F, 135F, 19F, 141F, 26F, 130F, 19F, 134F, 26F, 142F, 19F, 148F, 26F, 149F, 19F, 153F, 25F, 154F, 19F, 158F, 25F),
                // helmet_light_right
                cube(-5.1F, -5.7F, -2.5F, -4.5F, -4.5F, -1.4F, 159F, 19F, 163F, 23F, 169F, 19F, 173F, 23F, 164F, 19F, 168F, 23F, 174F, 19F, 178F, 23F, 179F, 19F, 183F, 23F, 184F, 19F, 188F, 23F),
                // helmet_antenna
                cube(4.55F, -10.2F, 0.2F, 4.95F, -5.8F, 0.6F, 189F, 19F, 193F, 28F, 199F, 19F, 203F, 28F, 194F, 19F, 198F, 28F, 204F, 19F, 208F, 28F, 209F, 19F, 213F, 23F, 214F, 19F, 218F, 23F),
                // helmet_neck_ring
                cube(-4.1F, -0.3F, -4.1F, 4.1F, 0.2F, 4.1F, 219F, 19F, 235F, 23F, 0F, 29F, 16F, 33F, 236F, 19F, 252F, 23F, 17F, 29F, 33F, 33F, 34F, 29F, 50F, 45F, 51F, 29F, 67F, 45F)
        ), PartPose.ZERO, Map.of());

        ModelPart hat = part(List.of(), PartPose.ZERO, Map.of());

        ModelPart o2TankRight = part(List.of(
                // plss_o2_tank_right
                cube(-3.3F, 2.0F, 5.05F, -0.3F, 9.8F, 7.4F, 54F, 72F, 58F, 88F, 64F, 72F, 68F, 88F, 59F, 72F, 63F, 88F, 69F, 72F, 73F, 88F, 74F, 72F, 78F, 76F, 79F, 72F, 83F, 76F)
        ), PartPose.ZERO, Map.of());

        ModelPart o2TankLeft = part(List.of(
                // plss_o2_tank_left
                cube(-0.7F, 2.0F, 5.05F, 3.3F, 9.8F, 7.4F, 84F, 72F, 88F, 88F, 94F, 72F, 98F, 88F, 89F, 72F, 93F, 88F, 99F, 72F, 103F, 88F, 104F, 72F, 108F, 76F, 109F, 72F, 113F, 76F)
        ), PartPose.ZERO, Map.of());

        ModelPart body = part(List.of(
                // torso_suit_main
                cube(-4.2F, 0.2F, -2.2F, 4.2F, 11.8F, 2.2F, 68F, 29F, 85F, 52F, 104F, 29F, 113F, 52F, 86F, 29F, 103F, 52F, 114F, 29F, 123F, 52F, 124F, 29F, 141F, 38F, 142F, 29F, 159F, 38F),
                // chest_dcm_unit
                cube(-2.5F, 2.2F, -3.3F, 2.5F, 7.5F, -2.15F, 160F, 29F, 170F, 40F, 182F, 29F, 186F, 40F, 171F, 29F, 181F, 40F, 187F, 29F, 191F, 40F, 192F, 29F, 202F, 33F, 203F, 29F, 213F, 33F),
                // chest_hud_display
                cube(-1.8F, 2.8F, -3.55F, 1.8F, 4.9F, -3.25F, 214F, 29F, 221F, 33F, 230F, 29F, 234F, 33F, 222F, 29F, 229F, 33F, 235F, 29F, 239F, 33F, 240F, 29F, 247F, 33F, 248F, 29F, 255F, 33F),
                // chest_brazil_flag
                cube(-2.1F, 5.4F, -3.55F, -0.2F, 7.0F, -3.25F, 0F, 53F, 4F, 57F, 10F, 53F, 14F, 57F, 5F, 53F, 9F, 57F, 15F, 53F, 19F, 57F, 20F, 53F, 24F, 57F, 25F, 53F, 29F, 57F),
                // chest_valve_right
                cube(0.4F, 5.5F, -3.55F, 2.0F, 6.9F, -3.25F, 30F, 53F, 34F, 57F, 40F, 53F, 44F, 57F, 35F, 53F, 39F, 57F, 45F, 53F, 49F, 57F, 50F, 53F, 54F, 57F, 55F, 53F, 59F, 57F),
                // waist_belt
                cube(-4.4F, 11.0F, -2.4F, 4.4F, 12.2F, 2.4F, 60F, 53F, 78F, 57F, 98F, 53F, 108F, 57F, 79F, 53F, 97F, 57F, 109F, 53F, 119F, 57F, 120F, 53F, 138F, 63F, 139F, 53F, 157F, 63F),
                // plss_backpack_body
                cube(-3.6F, 1.2F, 2.15F, 3.6F, 10.4F, 5.1F, 158F, 53F, 172F, 71F, 188F, 53F, 194F, 71F, 173F, 53F, 187F, 71F, 195F, 53F, 201F, 71F, 202F, 53F, 216F, 59F, 217F, 53F, 231F, 59F),
                // plss_top_cap
                cube(-1.3F, -1.7F, 1.3F, 1.3F, 1.2F, 3.8F, 232F, 53F, 245F, 57F, 14F, 72F, 19F, 76F, 0F, 72F, 13F, 76F, 20F, 72F, 25F, 76F, 26F, 72F, 39F, 77F, 40F, 72F, 53F, 77F),
                // plss_brazil_flag
                cube(-2.0F, 4.7F, 5.05F, 2.0F, 7.5F, 5.35F, 114F, 72F, 122F, 78F, 132F, 72F, 136F, 78F, 123F, 72F, 131F, 78F, 137F, 72F, 141F, 78F, 142F, 72F, 150F, 76F, 151F, 72F, 159F, 76F),
                // plss_status_bar
                cube(-2.4F, 2.0F, 5.05F, 2.4F, 3.0F, 5.35F, 160F, 72F, 170F, 76F, 182F, 72F, 186F, 76F, 171F, 72F, 181F, 76F, 187F, 72F, 191F, 76F, 192F, 72F, 202F, 76F, 203F, 72F, 213F, 76F)
        ), PartPose.ZERO, Map.of("o2_tank_right", o2TankRight, "o2_tank_left", o2TankLeft));

        ModelPart rightArm = part(List.of(
                // r_arm_sleeve
                cube(-3.2F, -1.6F, -2.1F, 1.0F, 9.6F, 2.1F, 214F, 72F, 222F, 94F, 232F, 72F, 240F, 94F, 223F, 72F, 231F, 94F, 241F, 72F, 249F, 94F, 0F, 95F, 8F, 103F, 9F, 95F, 17F, 103F),
                // r_shoulder_pad
                cube(-3.6F, -1.9F, -2.4F, 1.1F, 1.8F, 2.4F, 18F, 95F, 27F, 102F, 38F, 95F, 48F, 102F, 28F, 95F, 37F, 102F, 49F, 95F, 59F, 102F, 60F, 95F, 69F, 105F, 70F, 95F, 79F, 105F),
                // r_shoulder_brazil_flag
                cube(-3.95F, -1.0F, -1.6F, -3.55F, 1.4F, 1.6F, 80F, 95F, 84F, 100F, 90F, 95F, 96F, 100F, 85F, 95F, 89F, 100F, 115F, 191F, 193F, 244F, 104F, 95F, 108F, 101F, 109F, 95F, 113F, 101F),
                // r_elbow_joint
                cube(-3.4F, 3.8F, -2.25F, 1.05F, 5.5F, 2.25F, 114F, 95F, 123F, 99F, 134F, 95F, 143F, 99F, 124F, 95F, 133F, 99F, 144F, 95F, 153F, 99F, 154F, 95F, 163F, 104F, 164F, 95F, 173F, 104F),
                // r_wrist_ring
                cube(-3.4F, 7.7F, -2.25F, 1.05F, 8.6F, 2.25F, 174F, 95F, 183F, 99F, 194F, 95F, 203F, 99F, 184F, 95F, 193F, 99F, 204F, 95F, 213F, 99F, 214F, 95F, 223F, 104F, 224F, 95F, 233F, 104F),
                // r_glove
                cube(-3.25F, 8.6F, -2.15F, 1.0F, 10.6F, 2.15F, 234F, 95F, 242F, 99F, 0F, 106F, 9F, 110F, 243F, 95F, 251F, 99F, 10F, 106F, 19F, 110F, 20F, 106F, 28F, 115F, 29F, 106F, 37F, 115F)
        ), PartPose.offset(-5.0F, 2.0F, 0.0F), Map.of());

        ModelPart leftArm = part(List.of(
                // l_arm_sleeve
                cube(-1.0F, -1.6F, -2.1F, 3.2F, 9.6F, 2.1F, 38F, 106F, 46F, 128F, 56F, 106F, 64F, 128F, 47F, 106F, 55F, 128F, 65F, 106F, 73F, 128F, 74F, 106F, 82F, 114F, 83F, 106F, 91F, 114F),
                // l_shoulder_pad
                cube(-1.1F, -1.9F, -2.4F, 3.6F, 1.8F, 2.4F, 92F, 106F, 101F, 113F, 112F, 106F, 122F, 113F, 102F, 106F, 111F, 113F, 123F, 106F, 133F, 113F, 134F, 106F, 143F, 116F, 144F, 106F, 153F, 116F),
                // l_elbow_joint
                cube(-1.05F, 3.8F, -2.25F, 3.4F, 5.5F, 2.25F, 188F, 106F, 197F, 110F, 208F, 106F, 217F, 110F, 198F, 106F, 207F, 110F, 218F, 106F, 227F, 110F, 228F, 106F, 237F, 115F, 238F, 106F, 247F, 115F),
                // l_wrist_computer
                cube(3.15F, 5.8F, -1.5F, 3.85F, 7.7F, 1.5F, 248F, 106F, 252F, 110F, 5F, 129F, 11F, 133F, 0F, 129F, 4F, 133F, 12F, 129F, 18F, 133F, 19F, 129F, 23F, 135F, 24F, 129F, 28F, 135F),
                // l_wrist_screen
                cube(3.8F, 6.1F, -1.1F, 4.05F, 7.4F, 1.1F, 29F, 129F, 33F, 133F, 39F, 129F, 43F, 133F, 34F, 129F, 38F, 133F, 44F, 129F, 48F, 133F, 49F, 129F, 53F, 133F, 54F, 129F, 58F, 133F),
                // l_wrist_ring
                cube(-1.05F, 7.7F, -2.25F, 3.4F, 8.6F, 2.25F, 59F, 129F, 68F, 133F, 79F, 129F, 88F, 133F, 69F, 129F, 78F, 133F, 89F, 129F, 98F, 133F, 99F, 129F, 108F, 138F, 109F, 129F, 118F, 138F),
                // l_glove
                cube(-1.0F, 8.6F, -2.15F, 3.25F, 10.6F, 2.15F, 119F, 129F, 127F, 133F, 137F, 129F, 146F, 133F, 128F, 129F, 136F, 133F, 147F, 129F, 156F, 133F, 157F, 129F, 165F, 138F, 166F, 129F, 174F, 138F)
        ), PartPose.offset(5.0F, 2.0F, 0.0F), Map.of());

        ModelPart rightLeg = part(List.of(
                // r_boot_upper
                cube(-2.3F, 8.8F, -2.4F, 2.15F, 11.1F, 2.3F, 60F, 150F, 69F, 155F, 80F, 150F, 89F, 155F, 70F, 150F, 79F, 155F, 90F, 150F, 99F, 155F, 100F, 150F, 109F, 159F, 110F, 150F, 119F, 159F),
                // r_boot_trim
                cube(-2.4F, 9.0F, -2.5F, 2.25F, 9.6F, 2.4F, 120F, 150F, 129F, 154F, 140F, 150F, 150F, 154F, 130F, 150F, 139F, 154F, 151F, 150F, 161F, 154F, 162F, 150F, 171F, 160F, 172F, 150F, 181F, 160F),
                // r_boot_sole
                cube(-2.5F, 11.1F, -2.8F, 2.3F, 12.0F, 2.5F, 182F, 150F, 192F, 154F, 204F, 150F, 215F, 154F, 193F, 150F, 203F, 154F, 216F, 150F, 227F, 154F, 228F, 150F, 238F, 161F, 239F, 150F, 249F, 161F)
        ), PartPose.offset(-1.9F, 12.0F, 0.0F), Map.of());

        ModelPart leftLeg = part(List.of(
                // l_boot_upper
                cube(-2.15F, 8.8F, -2.4F, 2.3F, 11.1F, 2.3F, 136F, 162F, 145F, 167F, 156F, 162F, 165F, 167F, 146F, 162F, 155F, 167F, 166F, 162F, 175F, 167F, 176F, 162F, 185F, 171F, 186F, 162F, 195F, 171F),
                // l_boot_trim
                cube(-2.25F, 9.0F, -2.5F, 2.4F, 9.6F, 2.4F, 196F, 162F, 205F, 166F, 216F, 162F, 226F, 166F, 206F, 162F, 215F, 166F, 227F, 162F, 237F, 166F, 238F, 162F, 247F, 172F, 0F, 183F, 9F, 193F),
                // l_boot_sole
                cube(-2.3F, 11.1F, -2.8F, 2.5F, 12.0F, 2.5F, 10F, 183F, 20F, 187F, 32F, 183F, 43F, 187F, 21F, 183F, 31F, 187F, 44F, 183F, 55F, 187F, 56F, 183F, 66F, 194F, 67F, 183F, 77F, 194F)
        ), PartPose.offset(1.9F, 12.0F, 0.0F), Map.of());

        return part(List.of(), PartPose.ZERO, Map.of(
                "head", head,
                "hat", hat,
                "body", body,
                "right_arm", rightArm,
                "left_arm", leftArm,
                "right_leg", rightLeg,
                "left_leg", leftLeg
        ));
    }

    private static PerFaceUvCube cube(
            float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
            float nu1, float nv1, float nu2, float nv2,
            float eu1, float ev1, float eu2, float ev2,
            float su1, float sv1, float su2, float sv2,
            float wu1, float wv1, float wu2, float wv2,
            float uu1, float uv1, float uu2, float uv2,
            float du1, float dv1, float du2, float dv2) {
        return new PerFaceUvCube(
                minX, minY, minZ, maxX, maxY, maxZ,
                nu1, nv1, nu2, nv2,
                eu1, ev1, eu2, ev2,
                su1, sv1, su2, sv2,
                wu1, wv1, wu2, wv2,
                uu1, uv1, uu2, uv2,
                du1, dv1, du2, dv2
        );
    }

    private static final class PerFaceUvCube extends ModelPart.Cube {
        private final Quad[] quads;

        private PerFaceUvCube(
                float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
                float nu1, float nv1, float nu2, float nv2,
                float eu1, float ev1, float eu2, float ev2,
                float su1, float sv1, float su2, float sv2,
                float wu1, float wv1, float wu2, float wv2,
                float uu1, float uv1, float uu2, float uv2,
                float du1, float dv1, float du2, float dv2) {
            super(0, 0, minX, minY, minZ, maxX - minX, maxY - minY, maxZ - minZ,
                    0.0F, 0.0F, 0.0F, false, TEX_SIZE, TEX_SIZE, EnumSet.allOf(Direction.class));
            this.quads = new Quad[]{
                    // NORTH (-Z)
                    quad(0, 0, -1,
                            maxX, minY, minZ, nu1, nv1,
                            minX, minY, minZ, nu2, nv1,
                            minX, maxY, minZ, nu2, nv2,
                            maxX, maxY, minZ, nu1, nv2),
                    // EAST (+X)
                    quad(1, 0, 0,
                            maxX, minY, maxZ, eu1, ev1,
                            maxX, minY, minZ, eu2, ev1,
                            maxX, maxY, minZ, eu2, ev2,
                            maxX, maxY, maxZ, eu1, ev2),
                    // SOUTH (+Z)
                    quad(0, 0, 1,
                            minX, minY, maxZ, su1, sv1,
                            maxX, minY, maxZ, su2, sv1,
                            maxX, maxY, maxZ, su2, sv2,
                            minX, maxY, maxZ, su1, sv2),
                    // WEST (-X)
                    quad(-1, 0, 0,
                            minX, minY, minZ, wu1, wv1,
                            minX, minY, maxZ, wu2, wv1,
                            minX, maxY, maxZ, wu2, wv2,
                            minX, maxY, minZ, wu1, wv2),
                    // UP (-Y in MC)
                    quad(0, -1, 0,
                            minX, minY, minZ, uu1, uv1,
                            minX, minY, maxZ, uu1, uv2,
                            maxX, minY, maxZ, uu2, uv2,
                            maxX, minY, minZ, uu2, uv1),
                    // DOWN (+Y in MC)
                    quad(0, 1, 0,
                            minX, maxY, maxZ, du1, dv1,
                            minX, maxY, minZ, du1, dv2,
                            maxX, maxY, minZ, du2, dv2,
                            maxX, maxY, maxZ, du2, dv1)
            };
        }

        private static Quad quad(
                float nx, float ny, float nz,
                float x0, float y0, float z0, float u0, float v0,
                float x1, float y1, float z1, float u1, float v1,
                float x2, float y2, float z2, float u2, float v2,
                float x3, float y3, float z3, float u3, float v3) {
            return new Quad(
                    new Vector3f(nx, ny, nz),
                    new float[]{x0, x1, x2, x3},
                    new float[]{y0, y1, y2, y3},
                    new float[]{z0, z1, z2, z3},
                    new float[]{u0 / TEX_SIZE, u1 / TEX_SIZE, u2 / TEX_SIZE, u3 / TEX_SIZE},
                    new float[]{v0 / TEX_SIZE, v1 / TEX_SIZE, v2 / TEX_SIZE, v3 / TEX_SIZE}
            );
        }

        @Override
        public void compile(PoseStack.Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
            Matrix4f matrix4f = pose.pose();
            Vector3f normalVec = new Vector3f();
            Vector3f posVec = new Vector3f();
            for (Quad q : quads) {
                pose.transformNormal(q.normal, normalVec);
                for (int i = 0; i < 4; i++) {
                    matrix4f.transformPosition(q.x[i] / 16.0F, q.y[i] / 16.0F, q.z[i] / 16.0F, posVec);
                    buffer.addVertex(posVec.x(), posVec.y(), posVec.z(), color, q.u[i], q.v[i],
                            packedOverlay, packedLight, normalVec.x(), normalVec.y(), normalVec.z());
                }
            }
        }
    }

    private record Quad(Vector3f normal, float[] x, float[] y, float[] z, float[] u, float[] v) {
    }
}
