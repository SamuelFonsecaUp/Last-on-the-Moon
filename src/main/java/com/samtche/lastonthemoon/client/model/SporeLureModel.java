package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.SporeLureEntity;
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
 * 64x64 voxel model for the rooted Spore Lure mushroom turret with hinged jaw cap,
 * 3-sided teeth, glowing cyan lure nodes, and mossy ground-anchored root tufts.
 */
public class SporeLureModel<T extends SporeLureEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "spore_lure"), "main");

    private final ModelPart root;
    private final ModelPart stalk;
    private final ModelPart lureCap;

    public SporeLureModel(ModelPart root) {
        this.root = root;
        this.stalk = root.getChild("stalk");
        this.lureCap = this.stalk.getChild("lower_jaw").getChild("lure_cap");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition stalk = root.addOrReplaceChild("stalk",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition lowerJaw = stalk.addOrReplaceChild("lower_jaw",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .addBox(-5.0F, -3.0F, -5.0F, 10.0F, 3.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -3.0F, 0.0F));

        // Teeth along front, left & right edges of lower jaw
        for (int i = -3; i <= 3; i += 2) {
            lowerJaw.addOrReplaceChild("lt_f_" + i,
                    CubeListBuilder.create().texOffs(42, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                    PartPose.offset(i, -3.0F, -4.2F));
            lowerJaw.addOrReplaceChild("lt_l_" + i,
                    CubeListBuilder.create().texOffs(42, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                    PartPose.offset(4.2F, -3.0F, i));
            lowerJaw.addOrReplaceChild("lt_r_" + i,
                    CubeListBuilder.create().texOffs(42, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                    PartPose.offset(-4.2F, -3.0F, i));
        }

        PartDefinition lureCap = lowerJaw.addOrReplaceChild("lure_cap",
                CubeListBuilder.create()
                        .texOffs(0, 28)
                        .addBox(-6.0F, -4.0F, -11.0F, 12.0F, 4.0F, 12.0F, CubeDeformation.NONE)
                        .texOffs(0, 46)
                        .addBox(-4.0F, -7.0F, -9.0F, 8.0F, 3.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -3.0F, 5.0F));

        for (int i = -4; i <= 4; i += 2) {
            lureCap.addOrReplaceChild("ut_f_" + i,
                    CubeListBuilder.create().texOffs(42, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                    PartPose.offset(i, 0.0F, -10.2F));
        }

        // 4 fixed ground-anchored root limbs + mossy tufts
        float[][] limbDirs = {{2.5F, -2.5F, 0.785F}, {-2.5F, -2.5F, -0.785F}, {2.5F, 2.5F, 2.356F}, {-2.5F, 2.5F, -2.356F}};
        float[][] tuftPos = {{5.2F, 5.2F}, {-5.2F, 5.2F}, {5.2F, -5.2F}, {-5.2F, -5.2F}};
        for (int i = 0; i < 4; i++) {
            stalk.addOrReplaceChild("limb_" + i,
                    CubeListBuilder.create()
                            .texOffs(32, 0)
                            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.5F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(limbDirs[i][0], 2.0F, limbDirs[i][1], -0.35F, limbDirs[i][2], 0.0F));

            root.addOrReplaceChild("moss_tuft_" + i,
                    CubeListBuilder.create()
                            .texOffs(44, 4)
                            .addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                    PartPose.offset(tuftPos[i][0], 24.0F, tuftPos[i][1]));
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
        float targetJaw = entity.isAwake()
                ? -0.58F - Math.abs(Mth.sin(ageInTicks * 0.22F)) * 0.18F
                : -0.06F + Mth.sin(ageInTicks * 0.08F) * 0.03F;
        this.lureCap.xRot = targetJaw;
        this.stalk.yRot = netHeadYaw * Mth.DEG_TO_RAD;
    }
}
