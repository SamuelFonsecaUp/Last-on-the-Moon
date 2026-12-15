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
 * 3D EVA Space Suit (EVA Tier 1 MK-IV) armor model built directly from {@code basic_eva_layer_1.geo.json}
 * with per-face UVs on a 1024x1024 texture atlas and dynamic O2 tank visibility.
 */
public class BasicEvaArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_1 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_1"), "main");
    public static final ModelLayerLocation LAYER_2 =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "basic_eva_armor_2"), "main");

    private static final float TEX_SIZE = 1024.0F;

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
        return LayerDefinition.create(HumanoidModel.createMesh(net.minecraft.client.model.geom.builders.CubeDeformation.NONE, 0.0F), 1024, 1024);
    }

    public static LayerDefinition createLayer2() {
        return LayerDefinition.create(new MeshDefinition(), 1024, 1024);
    }

    private static ModelPart part(List<ModelPart.Cube> cubes, PartPose pose, Map<String, ModelPart> children) {
        ModelPart p = new ModelPart(cubes, children);
        p.setInitialPose(pose);
        p.loadPose(pose);
        return p;
    }

    private static ModelPart buildRoot(boolean isLayer1) {
        if (!isLayer1) {
            // Layer 2: Leggings
            ModelPart head = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart hat = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart body = part(List.of(), PartPose.ZERO, Map.of());
            ModelPart rightArm = part(List.of(), PartPose.offset(-5.0F, 2.0F, 0.0F), Map.of());
            ModelPart leftArm = part(List.of(), PartPose.offset(5.0F, 2.0F, 0.0F), Map.of());

            ModelPart rightLeg = part(List.of(
                    cube(-2.32F, 0F, -2.18F, 1.78F, 8.45F, 2.18F, 571F, 517F, 596F, 568F, 600F, 517F, 626F, 568F, 630F, 517F, 655F, 568F, 659F, 517F, 685F, 568F, 689F, 517F, 714F, 543F, 718F, 517F, 743F, 543F),
                    cube(-1.93F, 0.35F, -2.52F, 1.39F, 3.6F, -2.18F, 747F, 517F, 767F, 537F, 771F, 517F, 773F, 537F, 777F, 517F, 797F, 537F, 801F, 517F, 803F, 537F, 807F, 517F, 827F, 519F, 831F, 517F, 851F, 519F),
                    cube(-2.77F, 1.05F, -1.5F, -2.07F, 4F, 1.5F, 855F, 517F, 859F, 535F, 863F, 517F, 881F, 535F, 885F, 517F, 889F, 535F, 893F, 517F, 911F, 535F, 915F, 517F, 919F, 535F, 923F, 517F, 927F, 535F),
                    cube(-2.35F, 4.5F, -2.25F, 1.81F, 6.45F, 2.25F, 931F, 517F, 956F, 529F, 960F, 517F, 987F, 529F, 991F, 517F, 1016F, 529F, 2F, 572F, 29F, 584F, 33F, 572F, 58F, 599F, 62F, 572F, 87F, 599F),
                    cube(-1.99F, 4.4F, -2.78F, 1.45F, 6.32F, -2.23F, 91F, 572F, 112F, 584F, 116F, 572F, 119F, 584F, 123F, 572F, 144F, 584F, 148F, 572F, 151F, 584F, 155F, 572F, 176F, 575F, 180F, 572F, 201F, 575F),
                    cube(-1.91F, 6.5F, -2.52F, 1.37F, 8.28F, -2.18F, 205F, 572F, 225F, 583F, 229F, 572F, 231F, 583F, 235F, 572F, 255F, 583F, 259F, 572F, 261F, 583F, 265F, 572F, 285F, 574F, 289F, 572F, 309F, 574F),
                    cube(-2.05F, 1.05F, -2.82F, 1.65F, 3.65F, -2.3F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F)
            ), PartPose.offset(-1.9F, 12.0F, 0.0F), Map.of());

            ModelPart leftLeg = part(List.of(
                    cube(-1.78F, 0F, -2.18F, 2.32F, 8.45F, 2.18F, 114F, 608F, 139F, 659F, 143F, 608F, 169F, 659F, 173F, 608F, 198F, 659F, 202F, 608F, 228F, 659F, 232F, 608F, 257F, 634F, 261F, 608F, 286F, 634F),
                    cube(-1.39F, 0.35F, -2.52F, 1.93F, 3.6F, -2.18F, 290F, 608F, 310F, 628F, 314F, 608F, 316F, 628F, 320F, 608F, 340F, 628F, 344F, 608F, 346F, 628F, 350F, 608F, 370F, 610F, 374F, 608F, 394F, 610F),
                    cube(2.07F, 1.05F, -1.5F, 2.77F, 4F, 1.5F, 398F, 608F, 402F, 626F, 406F, 608F, 424F, 626F, 428F, 608F, 432F, 626F, 436F, 608F, 454F, 626F, 458F, 608F, 462F, 626F, 466F, 608F, 470F, 626F),
                    cube(-1.81F, 4.5F, -2.25F, 2.35F, 6.45F, 2.25F, 474F, 608F, 499F, 620F, 503F, 608F, 530F, 620F, 534F, 608F, 559F, 620F, 563F, 608F, 590F, 620F, 594F, 608F, 619F, 635F, 623F, 608F, 648F, 635F),
                    cube(-1.45F, 4.4F, -2.78F, 1.99F, 6.32F, -2.23F, 652F, 608F, 673F, 620F, 677F, 608F, 680F, 620F, 684F, 608F, 705F, 620F, 709F, 608F, 712F, 620F, 716F, 608F, 737F, 611F, 741F, 608F, 762F, 611F),
                    cube(-1.37F, 6.5F, -2.52F, 1.91F, 8.28F, -2.18F, 766F, 608F, 786F, 619F, 790F, 608F, 792F, 619F, 796F, 608F, 816F, 619F, 820F, 608F, 822F, 619F, 826F, 608F, 846F, 610F, 850F, 608F, 870F, 610F),
                    cube(-1.65F, 1.05F, -2.82F, 2.05F, 3.65F, -2.3F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F)
            ), PartPose.offset(1.9F, 12.0F, 0.0F), Map.of());

            return new ModelPart(List.of(), Map.of(
                    "head", head,
                    "hat", hat,
                    "body", body,
                    "right_arm", rightArm,
                    "left_arm", leftArm,
                    "right_leg", rightLeg,
                    "left_leg", leftLeg
            ));
        }

        // Layer 1: Helmet, Chestplate (with toggleable O2 tanks), Arms, and Boots
        ModelPart head = part(List.of(
                    cube(-4.55F, -8F, -4.1F, 4.55F, -0.2F, 4.15F, 2F, 2F, 57F, 49F, 61F, 2F, 111F, 49F, 115F, 2F, 170F, 49F, 174F, 2F, 224F, 49F, 228F, 2F, 283F, 52F, 287F, 2F, 342F, 52F),
                    cube(-3.95F, -8.55F, -3.65F, 3.95F, -8F, 3.65F, 346F, 2F, 393F, 5F, 397F, 2F, 441F, 5F, 445F, 2F, 492F, 5F, 496F, 2F, 540F, 5F, 544F, 2F, 591F, 46F, 595F, 2F, 642F, 46F),
                    cube(-4.05F, -1.05F, -3.7F, 4.05F, 0.1F, 3.7F, 646F, 2F, 695F, 9F, 699F, 2F, 743F, 9F, 747F, 2F, 796F, 9F, 800F, 2F, 844F, 9F, 848F, 2F, 897F, 46F, 901F, 2F, 950F, 46F),
                    cube(-3.05F, -0.12F, -2.75F, 3.05F, 0.65F, 2.75F, 954F, 2F, 991F, 7F, 2F, 56F, 35F, 61F, 39F, 56F, 76F, 61F, 80F, 56F, 113F, 61F, 117F, 56F, 154F, 89F, 158F, 56F, 195F, 89F),
                    cube(-4.23F, -6.95F, -4.73F, 4.23F, -1.45F, -4.08F, 199F, 56F, 250F, 89F, 254F, 56F, 258F, 89F, 262F, 56F, 313F, 89F, 317F, 56F, 321F, 89F, 325F, 56F, 376F, 60F, 380F, 56F, 431F, 60F),
                    cube(-3.95F, -6.65F, -4.93F, 3.95F, -1.75F, -4.73F, 435F, 56F, 482F, 85F, 486F, 56F, 487F, 85F, 491F, 56F, 538F, 85F, 542F, 56F, 543F, 85F, 547F, 56F, 594F, 57F, 598F, 56F, 645F, 57F),
                    cube(-4.52F, -6.55F, -4.53F, -3.93F, -2F, -2.78F, 649F, 56F, 653F, 83F, 657F, 56F, 668F, 83F, 672F, 56F, 676F, 83F, 680F, 56F, 691F, 83F, 695F, 56F, 699F, 67F, 703F, 56F, 707F, 67F),
                    cube(-4.96F, -5.7F, -2.25F, -4.52F, -3.05F, 1.2F, 711F, 56F, 714F, 72F, 718F, 56F, 739F, 72F, 743F, 56F, 746F, 72F, 750F, 56F, 771F, 72F, 775F, 56F, 778F, 77F, 782F, 56F, 785F, 77F),
                    cube(-5.12F, -4.35F, -1.8F, -4.96F, -3.8F, -0.55F, 789F, 56F, 790F, 59F, 794F, 56F, 802F, 59F, 806F, 56F, 807F, 59F, 811F, 56F, 819F, 59F, 823F, 56F, 824F, 64F, 828F, 56F, 829F, 64F),
                    cube(-4.4F, -6.9F, 3.75F, -3.85F, -1.2F, 4.42F, 833F, 56F, 836F, 90F, 840F, 56F, 844F, 90F, 848F, 56F, 851F, 90F, 855F, 56F, 859F, 90F, 863F, 56F, 866F, 60F, 870F, 56F, 873F, 60F),
                    cube(3.93F, -6.55F, -4.53F, 4.52F, -2F, -2.78F, 877F, 56F, 881F, 83F, 885F, 56F, 896F, 83F, 900F, 56F, 904F, 83F, 908F, 56F, 919F, 83F, 923F, 56F, 927F, 67F, 931F, 56F, 935F, 67F),
                    cube(4.52F, -5.7F, -2.25F, 4.96F, -3.05F, 1.2F, 939F, 56F, 942F, 72F, 946F, 56F, 967F, 72F, 971F, 56F, 974F, 72F, 978F, 56F, 999F, 72F, 1003F, 56F, 1006F, 77F, 1010F, 56F, 1013F, 77F),
                    cube(4.96F, -4.35F, -1.8F, 5.12F, -3.8F, -0.55F, 1017F, 56F, 1018F, 59F, 2F, 94F, 10F, 97F, 14F, 94F, 15F, 97F, 19F, 94F, 27F, 97F, 31F, 94F, 32F, 102F, 36F, 94F, 37F, 102F),
                    cube(3.85F, -6.9F, 3.75F, 4.4F, -1.2F, 4.42F, 41F, 94F, 44F, 128F, 48F, 94F, 52F, 128F, 56F, 94F, 59F, 128F, 63F, 94F, 67F, 128F, 71F, 94F, 74F, 98F, 78F, 94F, 81F, 98F),
                    cube(-3.72F, -7.43F, -4.85F, 3.72F, -6.86F, -4F, 85F, 94F, 130F, 97F, 134F, 94F, 139F, 97F, 143F, 94F, 188F, 97F, 192F, 94F, 197F, 97F, 201F, 94F, 246F, 99F, 250F, 94F, 295F, 99F),
                    cube(-3.45F, -1.45F, -4.55F, 3.45F, -0.85F, -4.02F, 299F, 94F, 340F, 98F, 344F, 94F, 347F, 98F, 351F, 94F, 392F, 98F, 396F, 94F, 399F, 98F, 403F, 94F, 444F, 97F, 448F, 94F, 489F, 97F),
                    cube(-1.6F, -1.33F, -4.72F, 1.6F, -1.02F, -4.55F, 493F, 94F, 512F, 96F, 516F, 94F, 517F, 96F, 521F, 94F, 540F, 96F, 544F, 94F, 545F, 96F, 549F, 94F, 568F, 95F, 572F, 94F, 591F, 95F),
                    cube(-2.55F, -6.45F, 4.15F, 2.55F, -2F, 4.48F, 595F, 94F, 626F, 121F, 630F, 94F, 632F, 121F, 636F, 94F, 667F, 121F, 671F, 94F, 673F, 121F, 677F, 94F, 708F, 96F, 712F, 94F, 743F, 96F),
                    cube(-1.85F, -5.25F, 4.48F, 1.85F, -4.1F, 4.56F, 747F, 94F, 769F, 101F, 773F, 94F, 774F, 101F, 778F, 94F, 800F, 101F, 804F, 94F, 805F, 101F, 809F, 94F, 831F, 95F, 835F, 94F, 857F, 95F),
                    cube(3.5F, -7.15F, 2.65F, 4.55F, -6.15F, 3.65F, 861F, 94F, 867F, 100F, 871F, 94F, 877F, 100F, 881F, 94F, 887F, 100F, 891F, 94F, 897F, 100F, 901F, 94F, 907F, 100F, 911F, 94F, 917F, 100F),
                    cube(3.88F, -9.45F, 3F, 4.18F, -7.15F, 3.3F, 921F, 94F, 923F, 108F, 927F, 94F, 929F, 108F, 933F, 94F, 935F, 108F, 939F, 94F, 941F, 108F, 945F, 94F, 947F, 96F, 951F, 94F, 953F, 96F),
                    cube(3.83F, -9.6F, 2.95F, 4.23F, -9.25F, 3.35F, 957F, 94F, 959F, 96F, 963F, 94F, 965F, 96F, 969F, 94F, 971F, 96F, 975F, 94F, 977F, 96F, 981F, 94F, 983F, 96F, 987F, 94F, 989F, 96F)
        ), PartPose.ZERO, Map.of());

        ModelPart hat = part(List.of(), PartPose.ZERO, Map.of());

        ModelPart o2TankRight = part(List.of(
                    cube(-4.05F, 2.1F, 3.3F, -3.05F, 8F, 5.32F, 912F, 297F, 918F, 332F, 922F, 297F, 934F, 332F, 938F, 297F, 944F, 332F, 948F, 297F, 960F, 332F, 964F, 297F, 970F, 309F, 974F, 297F, 980F, 309F),
                    cube(-4.15F, 7.45F, 3.15F, -2.95F, 8F, 5.45F, 984F, 297F, 991F, 300F, 995F, 297F, 1009F, 300F, 1013F, 297F, 1020F, 300F, 2F, 336F, 16F, 339F, 20F, 336F, 27F, 350F, 31F, 336F, 38F, 350F),
                    cube(-4.15F, 2.15F, 3.15F, -2.95F, 2.7F, 5.45F, 42F, 336F, 49F, 339F, 53F, 336F, 67F, 339F, 71F, 336F, 78F, 339F, 82F, 336F, 96F, 339F, 100F, 336F, 107F, 350F, 111F, 336F, 118F, 350F),
                    cube(-3.1F, 4.2F, 6.03F, -2.5F, 7.6F, 6.18F, 122F, 336F, 126F, 356F, 130F, 336F, 131F, 356F, 135F, 336F, 139F, 356F, 143F, 336F, 144F, 356F, 148F, 336F, 152F, 337F, 156F, 336F, 160F, 337F)
        ), PartPose.ZERO, Map.of());

        ModelPart o2TankLeft = part(List.of(
                    cube(3.05F, 2.1F, 3.3F, 4.05F, 8F, 5.32F, 164F, 336F, 170F, 371F, 174F, 336F, 186F, 371F, 190F, 336F, 196F, 371F, 200F, 336F, 212F, 371F, 216F, 336F, 222F, 348F, 226F, 336F, 232F, 348F),
                    cube(2.95F, 7.45F, 3.15F, 4.15F, 8F, 5.45F, 236F, 336F, 243F, 339F, 247F, 336F, 261F, 339F, 265F, 336F, 272F, 339F, 276F, 336F, 290F, 339F, 294F, 336F, 301F, 350F, 305F, 336F, 312F, 350F),
                    cube(2.95F, 2.15F, 3.15F, 4.15F, 2.7F, 5.45F, 316F, 336F, 323F, 339F, 327F, 336F, 341F, 339F, 345F, 336F, 352F, 339F, 356F, 336F, 370F, 339F, 374F, 336F, 381F, 350F, 385F, 336F, 392F, 350F),
                    cube(2.5F, 4.2F, 6.03F, 3.1F, 7.6F, 6.18F, 396F, 336F, 400F, 356F, 404F, 336F, 405F, 356F, 409F, 336F, 413F, 356F, 417F, 336F, 418F, 356F, 422F, 336F, 426F, 337F, 430F, 336F, 434F, 337F)
        ), PartPose.ZERO, Map.of());

        ModelPart body = part(List.of(
                    cube(-4.35F, 0F, -2.38F, 4.35F, 12F, 2.38F, 2F, 132F, 54F, 204F, 58F, 132F, 87F, 204F, 91F, 132F, 143F, 204F, 147F, 132F, 176F, 204F, 180F, 132F, 232F, 161F, 236F, 132F, 288F, 161F),
                    cube(-4.48F, 0.6F, -2.65F, 4.48F, 3.6F, 2.5F, 292F, 132F, 346F, 150F, 350F, 132F, 381F, 150F, 385F, 132F, 439F, 150F, 443F, 132F, 474F, 150F, 478F, 132F, 532F, 163F, 536F, 132F, 590F, 163F),
                    cube(-3.15F, 2.65F, -2.88F, 3.15F, 6.75F, -2.36F, 594F, 132F, 632F, 157F, 636F, 132F, 639F, 157F, 643F, 132F, 681F, 157F, 685F, 132F, 688F, 157F, 692F, 132F, 730F, 135F, 734F, 132F, 772F, 135F),
                    cube(-2.15F, 3.4F, -3.38F, 2.15F, 6.45F, -2.86F, 776F, 132F, 802F, 150F, 806F, 132F, 809F, 150F, 813F, 132F, 839F, 150F, 843F, 132F, 846F, 150F, 850F, 132F, 876F, 135F, 880F, 132F, 906F, 135F),
                    cube(-1.82F, 3.7F, -3.55F, 1.82F, 5.2F, -3.38F, 910F, 132F, 932F, 141F, 936F, 132F, 937F, 141F, 941F, 132F, 963F, 141F, 967F, 132F, 968F, 141F, 972F, 132F, 994F, 133F, 998F, 132F, 1020F, 133F),
                    cube(-1.63F, 5.52F, -3.52F, -0.87F, 6.1F, -3.38F, 2F, 208F, 7F, 211F, 11F, 208F, 12F, 211F, 16F, 208F, 21F, 211F, 25F, 208F, 26F, 211F, 30F, 208F, 35F, 209F, 39F, 208F, 44F, 209F),
                    cube(-0.47F, 5.52F, -3.52F, 0.29F, 6.1F, -3.38F, 48F, 208F, 53F, 211F, 57F, 208F, 58F, 211F, 62F, 208F, 67F, 211F, 71F, 208F, 72F, 211F, 76F, 208F, 81F, 209F, 85F, 208F, 90F, 209F),
                    cube(0.69F, 5.52F, -3.52F, 1.45F, 6.1F, -3.38F, 94F, 208F, 99F, 211F, 103F, 208F, 104F, 211F, 108F, 208F, 113F, 211F, 117F, 208F, 118F, 211F, 122F, 208F, 127F, 209F, 131F, 208F, 136F, 209F),
                    cube(-3.65F, 1.3F, -2.77F, -1.25F, 2.45F, -2.65F, 140F, 208F, 154F, 215F, 158F, 208F, 159F, 215F, 163F, 208F, 177F, 215F, 181F, 208F, 182F, 215F, 186F, 208F, 200F, 209F, 204F, 208F, 218F, 209F),
                    cube(1.1F, 1.45F, -2.77F, 3.7F, 2.37F, -2.65F, 222F, 208F, 238F, 214F, 242F, 208F, 243F, 214F, 247F, 208F, 263F, 214F, 267F, 208F, 268F, 214F, 272F, 208F, 288F, 209F, 292F, 208F, 308F, 209F),
                    cube(-3.7F, 7.35F, -2.62F, 3.7F, 10F, -2.36F, 312F, 208F, 356F, 224F, 360F, 208F, 362F, 224F, 366F, 208F, 410F, 224F, 414F, 208F, 416F, 224F, 420F, 208F, 464F, 210F, 468F, 208F, 512F, 210F),
                    cube(-4.35F, 10.95F, -2.57F, 4.35F, 11.75F, 2.57F, 516F, 208F, 568F, 213F, 572F, 208F, 603F, 213F, 607F, 208F, 659F, 213F, 663F, 208F, 694F, 213F, 698F, 208F, 750F, 239F, 754F, 208F, 806F, 239F),
                    cube(-4.47F, 10.42F, -2.68F, 4.47F, 11F, 2.68F, 810F, 208F, 864F, 211F, 868F, 208F, 900F, 211F, 904F, 208F, 958F, 211F, 962F, 208F, 994F, 211F, 2F, 243F, 56F, 275F, 60F, 243F, 114F, 275F),
                    cube(-0.9F, 10.29F, -2.98F, 0.9F, 11.13F, -2.68F, 118F, 243F, 129F, 248F, 133F, 243F, 135F, 248F, 139F, 243F, 150F, 248F, 154F, 243F, 156F, 248F, 160F, 243F, 171F, 245F, 175F, 243F, 186F, 245F),
                    cube(-3.65F, 2.7F, -2.75F, -3F, 7F, -2.55F, 190F, 243F, 194F, 269F, 198F, 243F, 199F, 269F, 203F, 243F, 207F, 269F, 211F, 243F, 212F, 269F, 216F, 243F, 220F, 244F, 224F, 243F, 228F, 244F),
                    cube(-4.1F, 5.9F, -2.89F, -3.55F, 8.4F, -2.38F, 232F, 243F, 235F, 258F, 239F, 243F, 242F, 258F, 246F, 243F, 249F, 258F, 253F, 243F, 256F, 258F, 260F, 243F, 263F, 246F, 267F, 243F, 270F, 246F),
                    cube(-4.18F, 8F, -3F, -3.47F, 8.65F, -2.32F, 274F, 243F, 278F, 247F, 282F, 243F, 286F, 247F, 290F, 243F, 294F, 247F, 298F, 243F, 302F, 247F, 306F, 243F, 310F, 247F, 314F, 243F, 318F, 247F),
                    cube(3F, 2.7F, -2.75F, 3.65F, 7F, -2.55F, 322F, 243F, 326F, 269F, 330F, 243F, 331F, 269F, 335F, 243F, 339F, 269F, 343F, 243F, 344F, 269F, 348F, 243F, 352F, 244F, 356F, 243F, 360F, 244F),
                    cube(3.55F, 5.9F, -2.89F, 4.1F, 8.4F, -2.38F, 364F, 243F, 367F, 258F, 371F, 243F, 374F, 258F, 378F, 243F, 381F, 258F, 385F, 243F, 388F, 258F, 392F, 243F, 395F, 246F, 399F, 243F, 402F, 246F),
                    cube(3.47F, 8F, -3F, 4.18F, 8.65F, -2.32F, 406F, 243F, 410F, 247F, 414F, 243F, 418F, 247F, 422F, 243F, 426F, 247F, 430F, 243F, 434F, 247F, 438F, 243F, 442F, 247F, 446F, 243F, 450F, 247F),
                    cube(-3.85F, 0.6F, 2.3F, 3.85F, 9F, 3F, 454F, 243F, 500F, 293F, 504F, 243F, 508F, 293F, 512F, 243F, 558F, 293F, 562F, 243F, 566F, 293F, 570F, 243F, 616F, 247F, 620F, 243F, 666F, 247F),
                    cube(-3.75F, 0.9F, 2.95F, 3.75F, 8.65F, 5.7F, 670F, 243F, 715F, 290F, 719F, 243F, 735F, 290F, 739F, 243F, 784F, 290F, 788F, 243F, 804F, 290F, 808F, 243F, 853F, 259F, 857F, 243F, 902F, 259F),
                    cube(-3.05F, 1.45F, 5.7F, 3.05F, 7.95F, 6.03F, 906F, 243F, 943F, 282F, 947F, 243F, 949F, 282F, 953F, 243F, 990F, 282F, 994F, 243F, 996F, 282F, 2F, 297F, 39F, 299F, 43F, 297F, 80F, 299F),
                    cube(-3.6F, 0.45F, 3.05F, 3.6F, 1.25F, 5.72F, 84F, 297F, 127F, 302F, 131F, 297F, 147F, 302F, 151F, 297F, 194F, 302F, 198F, 297F, 214F, 302F, 218F, 297F, 261F, 313F, 265F, 297F, 308F, 313F),
                    cube(-3.6F, 8.3F, 3.05F, 3.6F, 9F, 5.72F, 312F, 297F, 355F, 301F, 359F, 297F, 375F, 301F, 379F, 297F, 422F, 301F, 426F, 297F, 442F, 301F, 446F, 297F, 489F, 313F, 493F, 297F, 536F, 313F),
                    cube(-2.15F, 4.6F, 6.03F, 2.15F, 7F, 6.28F, 540F, 297F, 566F, 311F, 570F, 297F, 572F, 311F, 576F, 297F, 602F, 311F, 606F, 297F, 608F, 311F, 612F, 297F, 638F, 299F, 642F, 297F, 668F, 299F),
                    cube(-1.25F, 2.45F, 6.03F, 1.25F, 3.85F, 6.24F, 672F, 297F, 687F, 305F, 691F, 297F, 692F, 305F, 696F, 297F, 711F, 305F, 715F, 297F, 716F, 305F, 720F, 297F, 735F, 298F, 739F, 297F, 754F, 298F),
                    cube(-2.65F, 1.62F, 6.04F, 2.65F, 2.25F, 6.15F, 758F, 297F, 790F, 301F, 794F, 297F, 795F, 301F, 799F, 297F, 831F, 301F, 835F, 297F, 836F, 301F, 840F, 297F, 872F, 298F, 876F, 297F, 908F, 298F),
                    cube(-2.85F, 2.45F, -3.08F, 2.85F, 5.65F, -2.48F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F),
                    cube(-2.45F, 6.75F, -3.02F, 2.45F, 9.45F, -2.48F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F),
                    cube(-2.9F, -0.2F, 5.55F, 2.9F, 1.9F, 6.22F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F, 700F, 860F, 732F, 892F)
        ), PartPose.ZERO, Map.of(
                "o2_tank_right", o2TankRight,
                "o2_tank_left", o2TankLeft
        ));

        ModelPart rightArm = part(List.of(
                    cube(-3.58F, -1.9F, -2.15F, 0.58F, 10F, 2.15F, 438F, 336F, 463F, 407F, 467F, 336F, 493F, 407F, 497F, 336F, 522F, 407F, 526F, 336F, 552F, 407F, 556F, 336F, 581F, 362F, 585F, 336F, 610F, 362F),
                    cube(-3.67F, -1.65F, -2.33F, 0.67F, 1.85F, 2.33F, 614F, 336F, 640F, 357F, 644F, 336F, 672F, 357F, 676F, 336F, 702F, 357F, 706F, 336F, 734F, 357F, 738F, 336F, 764F, 364F, 768F, 336F, 794F, 364F),
                    cube(-3.3F, -2.15F, -1.9F, 0.3F, -1.65F, 1.9F, 798F, 336F, 820F, 339F, 824F, 336F, 847F, 339F, 851F, 336F, 873F, 339F, 877F, 336F, 900F, 339F, 904F, 336F, 926F, 359F, 930F, 336F, 952F, 359F),
                    cube(-3.67F, 3.7F, -2.28F, 0.67F, 5.4F, 2.28F, 956F, 336F, 982F, 346F, 986F, 336F, 1013F, 346F, 2F, 411F, 28F, 421F, 32F, 411F, 59F, 421F, 63F, 411F, 89F, 438F, 93F, 411F, 119F, 438F),
                    cube(-2.85F, 3.55F, 2.28F, -0.15F, 5.52F, 2.62F, 123F, 411F, 139F, 423F, 143F, 411F, 145F, 423F, 149F, 411F, 165F, 423F, 169F, 411F, 171F, 423F, 175F, 411F, 191F, 413F, 195F, 411F, 211F, 413F),
                    cube(-3.2F, 5.65F, -2.53F, 0.2F, 8.25F, -2.15F, 215F, 411F, 235F, 427F, 239F, 411F, 241F, 427F, 245F, 411F, 265F, 427F, 269F, 411F, 271F, 427F, 275F, 411F, 295F, 413F, 299F, 411F, 319F, 413F),
                    cube(-3.63F, 8.45F, -2.22F, 0.63F, 9.1F, 2.22F, 323F, 411F, 349F, 415F, 353F, 411F, 380F, 415F, 384F, 411F, 410F, 415F, 414F, 411F, 441F, 415F, 445F, 411F, 471F, 438F, 475F, 411F, 501F, 438F),
                    cube(-3.52F, 9.1F, -2.15F, 0.52F, 10.15F, 2.15F, 505F, 411F, 529F, 417F, 533F, 411F, 559F, 417F, 563F, 411F, 587F, 417F, 591F, 411F, 617F, 417F, 621F, 411F, 645F, 437F, 649F, 411F, 673F, 437F),
                    cube(-3.1F, 9.2F, -2.43F, 0.1F, 10F, -2.15F, 677F, 411F, 696F, 416F, 700F, 411F, 702F, 416F, 706F, 411F, 725F, 416F, 729F, 411F, 731F, 416F, 735F, 411F, 754F, 413F, 758F, 411F, 777F, 413F),
                    cube(-3.08F, 6.4F, -2.9F, 0.08F, 8F, -2.52F, 883F, 411F, 902F, 421F, 906F, 411F, 908F, 421F, 912F, 411F, 931F, 421F, 935F, 411F, 937F, 421F, 941F, 411F, 960F, 413F, 964F, 411F, 983F, 413F),
                    cube(-2.78F, 6.65F, -3.04F, -0.22F, 7.75F, -2.9F, 987F, 411F, 1002F, 418F, 1006F, 411F, 1007F, 418F, 2F, 442F, 17F, 449F, 21F, 442F, 22F, 449F, 26F, 442F, 41F, 443F, 45F, 442F, 60F, 443F),
                    cube(-3.84F, -1.25F, -1.72F, -3.67F, 1.2F, 1.72F, 876F, 860F, 877F, 875F, 876F, 860F, 897F, 875F, 876F, 860F, 877F, 875F, 876F, 860F, 897F, 875F, 876F, 860F, 877F, 881F, 876F, 860F, 877F, 881F),
                    cube(-3.98F, -1.35F, -1.78F, -3.67F, 1.8F, 1.78F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F),
                    cube(-3.92F, 2.85F, -1.48F, -3.58F, 6.75F, 1.48F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F)
        ), PartPose.offset(-5.0F, 2.0F, 0.0F), Map.of());

        ModelPart leftArm = part(List.of(
                    cube(-0.58F, -1.9F, -2.15F, 3.58F, 10F, 2.15F, 64F, 442F, 89F, 513F, 93F, 442F, 119F, 513F, 123F, 442F, 148F, 513F, 152F, 442F, 178F, 513F, 182F, 442F, 207F, 468F, 211F, 442F, 236F, 468F),
                    cube(-0.67F, -1.65F, -2.33F, 3.67F, 1.85F, 2.33F, 240F, 442F, 266F, 463F, 270F, 442F, 298F, 463F, 302F, 442F, 328F, 463F, 332F, 442F, 360F, 463F, 364F, 442F, 390F, 470F, 394F, 442F, 420F, 470F),
                    cube(-0.3F, -2.15F, -1.9F, 3.3F, -1.65F, 1.9F, 424F, 442F, 446F, 445F, 450F, 442F, 473F, 445F, 477F, 442F, 499F, 445F, 503F, 442F, 526F, 445F, 530F, 442F, 552F, 465F, 556F, 442F, 578F, 465F),
                    cube(-0.67F, 3.7F, -2.28F, 3.67F, 5.4F, 2.28F, 582F, 442F, 608F, 452F, 612F, 442F, 639F, 452F, 643F, 442F, 669F, 452F, 673F, 442F, 700F, 452F, 704F, 442F, 730F, 469F, 734F, 442F, 760F, 469F),
                    cube(0.15F, 3.55F, 2.28F, 2.85F, 5.52F, 2.62F, 764F, 442F, 780F, 454F, 784F, 442F, 786F, 454F, 790F, 442F, 806F, 454F, 810F, 442F, 812F, 454F, 816F, 442F, 832F, 444F, 836F, 442F, 852F, 444F),
                    cube(-0.2F, 5.65F, -2.53F, 3.2F, 8.25F, -2.15F, 856F, 442F, 876F, 458F, 880F, 442F, 882F, 458F, 886F, 442F, 906F, 458F, 910F, 442F, 912F, 458F, 916F, 442F, 936F, 444F, 940F, 442F, 960F, 444F),
                    cube(-0.63F, 8.45F, -2.22F, 3.63F, 9.1F, 2.22F, 964F, 442F, 990F, 446F, 994F, 442F, 1021F, 446F, 2F, 517F, 28F, 521F, 32F, 517F, 59F, 521F, 63F, 517F, 89F, 544F, 93F, 517F, 119F, 544F),
                    cube(-0.52F, 9.1F, -2.15F, 3.52F, 10.15F, 2.15F, 123F, 517F, 147F, 523F, 151F, 517F, 177F, 523F, 181F, 517F, 205F, 523F, 209F, 517F, 235F, 523F, 239F, 517F, 263F, 543F, 267F, 517F, 291F, 543F),
                    cube(-0.1F, 9.2F, -2.43F, 3.1F, 10F, -2.15F, 295F, 517F, 314F, 522F, 318F, 517F, 320F, 522F, 324F, 517F, 343F, 522F, 347F, 517F, 349F, 522F, 353F, 517F, 372F, 519F, 376F, 517F, 395F, 519F),
                    cube(3.67F, -1.25F, -1.72F, 3.84F, 1.2F, 1.72F, 399F, 517F, 400F, 532F, 404F, 517F, 425F, 532F, 429F, 517F, 430F, 532F, 434F, 517F, 455F, 532F, 459F, 517F, 460F, 538F, 464F, 517F, 465F, 538F),
                    cube(3.67F, -1.35F, -1.78F, 3.98F, 1.8F, 1.78F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F),
                    cube(3.58F, 2.85F, -1.48F, 3.92F, 6.75F, 1.48F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F, 768F, 860F, 784F, 892F)
        ), PartPose.offset(5.0F, 2.0F, 0.0F), Map.of());

        ModelPart rightLeg = part(List.of(
                    cube(-2.37F, 8.35F, -2.62F, 1.83F, 11.35F, 2.28F, 313F, 572F, 338F, 590F, 342F, 572F, 371F, 590F, 375F, 572F, 400F, 590F, 404F, 572F, 433F, 590F, 437F, 572F, 462F, 601F, 466F, 572F, 491F, 601F),
                    cube(-2.42F, 8.42F, -2.65F, 1.88F, 9F, 2.32F, 495F, 572F, 521F, 575F, 525F, 572F, 555F, 575F, 559F, 572F, 585F, 575F, 589F, 572F, 619F, 575F, 623F, 572F, 649F, 602F, 653F, 572F, 679F, 602F),
                    cube(-2.39F, 10.05F, -3.05F, 1.85F, 11.22F, -2.6F, 683F, 572F, 708F, 579F, 712F, 572F, 715F, 579F, 719F, 572F, 744F, 579F, 748F, 572F, 751F, 579F, 755F, 572F, 780F, 575F, 784F, 572F, 809F, 575F),
                    cube(-2.4F, 11.21F, -3.05F, 1.86F, 11.96F, 2.32F, 813F, 572F, 839F, 576F, 843F, 572F, 875F, 576F, 879F, 572F, 905F, 576F, 909F, 572F, 941F, 576F, 945F, 572F, 971F, 604F, 975F, 572F, 1001F, 604F),
                    cube(-2.02F, 10.25F, 2.28F, 1.48F, 11.2F, 2.6F, 2F, 608F, 23F, 614F, 27F, 608F, 29F, 614F, 33F, 608F, 54F, 614F, 58F, 608F, 60F, 614F, 64F, 608F, 85F, 610F, 89F, 608F, 110F, 610F)
        ), PartPose.offset(-1.9F, 12.0F, 0.0F), Map.of());

        ModelPart leftLeg = part(List.of(
                    cube(-1.83F, 8.35F, -2.62F, 2.37F, 11.35F, 2.28F, 874F, 608F, 899F, 626F, 903F, 608F, 932F, 626F, 936F, 608F, 961F, 626F, 965F, 608F, 994F, 626F, 2F, 663F, 27F, 692F, 31F, 663F, 56F, 692F),
                    cube(-1.88F, 8.42F, -2.65F, 2.42F, 9F, 2.32F, 60F, 663F, 86F, 666F, 90F, 663F, 120F, 666F, 124F, 663F, 150F, 666F, 154F, 663F, 184F, 666F, 188F, 663F, 214F, 693F, 218F, 663F, 244F, 693F),
                    cube(-1.85F, 10.05F, -3.05F, 2.39F, 11.22F, -2.6F, 248F, 663F, 273F, 670F, 277F, 663F, 280F, 670F, 284F, 663F, 309F, 670F, 313F, 663F, 316F, 670F, 320F, 663F, 345F, 666F, 349F, 663F, 374F, 666F),
                    cube(-1.86F, 11.21F, -3.05F, 2.4F, 11.96F, 2.32F, 378F, 663F, 404F, 667F, 408F, 663F, 440F, 667F, 444F, 663F, 470F, 667F, 474F, 663F, 506F, 667F, 510F, 663F, 536F, 695F, 540F, 663F, 566F, 695F),
                    cube(-1.48F, 10.25F, 2.28F, 2.02F, 11.2F, 2.6F, 570F, 663F, 591F, 669F, 595F, 663F, 597F, 669F, 601F, 663F, 622F, 669F, 626F, 663F, 628F, 669F, 632F, 663F, 653F, 665F, 657F, 663F, 678F, 665F)
        ), PartPose.offset(1.9F, 12.0F, 0.0F), Map.of());

        return new ModelPart(List.of(), Map.of(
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
