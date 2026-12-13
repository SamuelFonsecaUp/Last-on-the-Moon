package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.ResonanceCystEntity;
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
 * Detailed 3D hierarchical model for the Resonance Cyst sentinel:
 * 8 animated creeping root tendrils, stepped armored mound, 8 curved chitinous petals,
 * tall multi-shard crimson crystal obelisk, and dual counter-rotating sonic rings.
 */
public class ResonanceCystModel<T extends ResonanceCystEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "resonance_cyst"), "main");

    private final ModelPart root;
    private final ModelPart spireGroup;
    private final ModelPart sonicRingInner;
    private final ModelPart sonicRingOuter;
    private final ModelPart[] petals = new ModelPart[8];
    private final ModelPart[] roots = new ModelPart[8];

    public ResonanceCystModel(ModelPart root) {
        this.root = root.getChild("root");
        this.spireGroup = this.root.getChild("spire_group");
        this.sonicRingInner = this.root.getChild("sonic_ring_inner");
        this.sonicRingOuter = this.root.getChild("sonic_ring_outer");
        for (int i = 0; i < 8; i++) {
            this.petals[i] = this.root.getChild("petal_" + i);
            this.roots[i] = this.root.getChild("root_tendril_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();

        PartDefinition root = partRoot.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Stepped armored base & collar
        root.addOrReplaceChild("base_mound",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.5F, -6.0F, -7.5F, 15.0F, 6.0F, 15.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        root.addOrReplaceChild("upper_mound",
                CubeListBuilder.create()
                        .texOffs(0, 21)
                        .addBox(-5.5F, -11.0F, -5.5F, 11.0F, 5.0F, 11.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        root.addOrReplaceChild("collar_ring",
                CubeListBuilder.create()
                        .texOffs(0, 37)
                        .addBox(-6.0F, -12.5F, -6.0F, 12.0F, 2.0F, 12.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // 8 Creeping Root Tendrils (animated when moving slowly)
        for (int i = 0; i < 8; i++) {
            float yaw = i * (Mth.PI / 4.0F);
            PartDefinition tendril = root.addOrReplaceChild("root_tendril_" + i,
                    CubeListBuilder.create()
                            .texOffs(46, 21)
                            .addBox(-1.5F, -3.5F, 5.5F, 3.0F, 3.5F, 6.0F, CubeDeformation.NONE),
                    PartPose.rotation(0.0F, yaw, 0.0F));
            tendril.addOrReplaceChild("tip",
                    CubeListBuilder.create()
                            .texOffs(46, 31)
                            .addBox(-1.0F, -2.0F, 11.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                    PartPose.ZERO);
        }

        // 8 Curved Chitinous Petals / Claws
        for (int i = 0; i < 8; i++) {
            float yaw = i * (Mth.PI / 4.0F);
            PartDefinition petalBase = root.addOrReplaceChild("petal_" + i,
                    CubeListBuilder.create()
                            .texOffs(46, 0)
                            .addBox(-1.5F, -11.0F, -1.5F, 3.0F, 11.0F, 3.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(
                            Mth.sin(yaw) * 6.2F,
                            -10.0F,
                            Mth.cos(yaw) * 6.2F,
                            0.36F * Mth.cos(yaw),
                            yaw,
                            -0.36F * Mth.sin(yaw)
                    ));

            petalBase.addOrReplaceChild("tip",
                    CubeListBuilder.create()
                            .texOffs(58, 0)
                            .addBox(-1.0F, -8.5F, -1.0F, 2.0F, 8.5F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, -0.54F, 0.0F, 0.0F));
        }

        // Central Crimson Crystal Obelisk + 6 Surrounding Shards
        PartDefinition spireGroup = root.addOrReplaceChild("spire_group", CubeListBuilder.create(),
                PartPose.offset(0.0F, -11.0F, 0.0F));

        spireGroup.addOrReplaceChild("spire_core",
                CubeListBuilder.create()
                        .texOffs(68, 0)
                        .addBox(-2.0F, -19.0F, -2.0F, 4.0F, 19.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        spireGroup.addOrReplaceChild("spire_tip",
                CubeListBuilder.create()
                        .texOffs(84, 0)
                        .addBox(-1.0F, -27.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        for (int i = 0; i < 6; i++) {
            float yaw = i * (Mth.PI / 3.0F);
            spireGroup.addOrReplaceChild("shard_" + i,
                    CubeListBuilder.create()
                            .texOffs(68, 23)
                            .addBox(-1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(Mth.sin(yaw) * 2.8F, 0.0F, Mth.cos(yaw) * 2.8F, 0.08F, yaw, 0.0F));
        }

        // Dual Counter-Rotating Sonic Interference Rings
        root.addOrReplaceChild("sonic_ring_inner",
                CubeListBuilder.create()
                        .texOffs(0, 52)
                        .addBox(-11.0F, 0.0F, -11.0F, 22.0F, 0.0F, 22.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -17.0F, 0.0F));

        root.addOrReplaceChild("sonic_ring_outer",
                CubeListBuilder.create()
                        .texOffs(0, 52)
                        .addBox(-14.0F, 0.0F, -14.0F, 28.0F, 0.0F, 28.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -21.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float pulse = Mth.sin(ageInTicks * 0.1F);
        this.spireGroup.y = -11.0F + pulse * 0.7F;

        // Counter-rotating sonic wave rings
        this.sonicRingInner.yRot = ageInTicks * 0.07F;
        this.sonicRingInner.y = -17.0F + Mth.cos(ageInTicks * 0.12F) * 1.1F;
        this.sonicRingOuter.yRot = -ageInTicks * 0.045F;
        this.sonicRingOuter.y = -21.0F + Mth.sin(ageInTicks * 0.12F) * 1.1F;

        // Breathing petals + slow creeping root tendril crawl
        for (int i = 0; i < 8; i++) {
            float yaw = i * (Mth.PI / 4.0F);
            float open = 0.36F + pulse * 0.05F;
            this.petals[i].xRot = open * Mth.cos(yaw);
            this.petals[i].zRot = -open * Mth.sin(yaw);

            float crawl = Mth.sin(limbSwing * 0.9F + i * 1.1F) * 0.22F * limbSwingAmount;
            this.roots[i].yRot = yaw + crawl * 0.5F;
            this.roots[i].xRot = Math.abs(crawl) * 0.35F;
        }
    }
}
