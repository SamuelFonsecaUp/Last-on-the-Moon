package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.CorruptedDrillDroneEntity;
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
 * Detailed 3D hierarchical model for the Corrupted Drill Drone matching the concept art:
 * riveted industrial hull, recessed glowing visor, spiked 3-stage mining drill,
 * 4-petal radar dish, crystal clusters, and multi-layered tapering plasma thrusters.
 */
public class CorruptedDrillDroneModel<T extends CorruptedDrillDroneEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "corrupted_drill_drone"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart drillGroup;
    private final ModelPart radarDish;
    private final ModelPart[] flameCores = new ModelPart[4];
    private final ModelPart[] flameOuters = new ModelPart[4];

    public CorruptedDrillDroneModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.drillGroup = this.body.getChild("drill_group");
        this.radarDish = this.body.getChild("radar_dish");
        for (int i = 0; i < 4; i++) {
            ModelPart pod = this.body.getChild("thruster_" + i);
            this.flameCores[i] = pod.getChild("flame_core");
            this.flameOuters[i] = pod.getChild("flame_outer");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();

        PartDefinition root = partRoot.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, -13.0F, 0.0F));

        // Main cubic industrial chassis
        body.addOrReplaceChild("chassis",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Front protruding armored visor housing + recessed glowing red eye
        body.addOrReplaceChild("visor_frame",
                CubeListBuilder.create()
                        .texOffs(48, 0)
                        .addBox(-3.5F, -4.0F, -7.8F, 7.0F, 7.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("visor_eye",
                CubeListBuilder.create()
                        .texOffs(48, 9)
                        .addBox(-2.0F, -2.5F, -8.2F, 4.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Heavy Drill Collar + 3-Stage Spiked Spinning Drill
        body.addOrReplaceChild("drill_collar",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .addBox(-3.5F, 0.5F, -8.5F, 7.0F, 7.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition drillGroup = body.addOrReplaceChild("drill_group", CubeListBuilder.create(),
                PartPose.offset(0.0F, 4.0F, -8.5F));

        drillGroup.addOrReplaceChild("drill_base",
                CubeListBuilder.create()
                        .texOffs(20, 24)
                        .addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 3.5F, CubeDeformation.NONE),
                PartPose.ZERO);

        drillGroup.addOrReplaceChild("drill_mid",
                CubeListBuilder.create()
                        .texOffs(38, 24)
                        .addBox(-1.75F, -1.75F, -7.0F, 3.5F, 3.5F, 3.5F, CubeDeformation.NONE),
                PartPose.ZERO);

        drillGroup.addOrReplaceChild("drill_tip",
                CubeListBuilder.create()
                        .texOffs(52, 24)
                        .addBox(-1.0F, -1.0F, -10.5F, 2.0F, 2.0F, 3.5F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Radial drill teeth so spinning is clearly visible
        for (int i = 0; i < 4; i++) {
            float angle = i * (Mth.PI / 2.0F);
            drillGroup.addOrReplaceChild("tooth_base_" + i,
                    CubeListBuilder.create().texOffs(52, 30).addBox(-0.5F, -3.5F, -2.5F, 1.0F, 1.2F, 1.5F),
                    PartPose.rotation(0.0F, 0.0F, angle));
            drillGroup.addOrReplaceChild("tooth_mid_" + i,
                    CubeListBuilder.create().texOffs(52, 30).addBox(-0.5F, -2.6F, -5.8F, 1.0F, 1.0F, 1.2F),
                    PartPose.rotation(0.0F, 0.0F, angle + 0.785F));
        }

        // Side Stabilizer Winglets with mounting blocks
        body.addOrReplaceChild("left_wing_mount",
                CubeListBuilder.create().texOffs(0, 34).addBox(5.5F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(14, 34).addBox(7.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08F));

        body.addOrReplaceChild("right_wing_mount",
                CubeListBuilder.create().texOffs(0, 34).addBox(-7.5F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(14, 34).addBox(-12.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.08F));

        // 4-Petal Curved Satellite Radar Dish + Angled Antenna
        PartDefinition radar = body.addOrReplaceChild("radar_dish",
                CubeListBuilder.create()
                        .texOffs(32, 34)
                        .addBox(-1.0F, -2.5F, -1.0F, 2.0F, 2.5F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition dishHead = radar.addOrReplaceChild("dish_head",
                CubeListBuilder.create()
                        .texOffs(40, 34)
                        .addBox(-0.5F, -2.5F, -2.5F, 1.0F, 1.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, -0.45F, 0.0F, 0.0F));

        // 4 flared dish petals
        dishHead.addOrReplaceChild("petal_top",
                CubeListBuilder.create().texOffs(48, 34).addBox(-2.0F, -4.5F, -0.5F, 4.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.35F, 0.0F, 0.0F));
        dishHead.addOrReplaceChild("petal_bottom",
                CubeListBuilder.create().texOffs(48, 34).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 2.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, -0.35F, 0.0F, 0.0F));
        dishHead.addOrReplaceChild("petal_left",
                CubeListBuilder.create().texOffs(48, 38).addBox(0.5F, -2.0F, -0.5F, 2.5F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.5F, -1.0F, 0.0F, 0.0F, -0.35F, 0.0F));
        dishHead.addOrReplaceChild("petal_right",
                CubeListBuilder.create().texOffs(48, 38).addBox(-3.0F, -2.0F, -0.5F, 2.5F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-0.5F, -1.0F, 0.0F, 0.0F, 0.35F, 0.0F));

        body.addOrReplaceChild("antenna_base",
                CubeListBuilder.create().texOffs(32, 34).addBox(2.5F, -7.0F, 2.5F, 2.0F, 1.0F, 2.0F),
                PartPose.ZERO);
        body.addOrReplaceChild("antenna",
                CubeListBuilder.create().texOffs(42, 42).addBox(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F),
                PartPose.offsetAndRotation(3.5F, -7.0F, 3.5F, -0.32F, 0.0F, 0.25F));

        // Multi-Spire Crimson Crystal Clusters (top-left and right-side)
        body.addOrReplaceChild("crystal_top_main",
                CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 4.5F, 2.0F),
                PartPose.offsetAndRotation(-3.5F, -6.0F, -2.5F, 0.15F, 0.2F, -0.22F));
        body.addOrReplaceChild("crystal_top_sub",
                CubeListBuilder.create().texOffs(24, 42).addBox(-0.75F, -3.0F, -0.75F, 1.5F, 3.0F, 1.5F),
                PartPose.offsetAndRotation(-4.6F, -6.0F, -1.5F, -0.2F, 0.5F, -0.48F));

        body.addOrReplaceChild("crystal_side_main",
                CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 4.5F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 2.0F, 2.5F, 0.1F, 0.0F, 1.15F));
        body.addOrReplaceChild("crystal_side_sub",
                CubeListBuilder.create().texOffs(24, 42).addBox(-0.75F, -3.0F, -0.75F, 1.5F, 3.0F, 1.5F),
                PartPose.offsetAndRotation(6.0F, 3.2F, 3.8F, -0.35F, 0.2F, 1.35F));

        // 4 Angled Thruster Pods with Multi-Layered Tapering Plasma Flames
        float[][] thrusterOffsets = {
                {-4.2F, 5.5F, -4.2F, 0.12F, -0.12F},
                {4.2F, 5.5F, -4.2F, 0.12F, 0.12F},
                {-4.2F, 5.5F, 4.2F, -0.12F, -0.12F},
                {4.2F, 5.5F, 4.2F, -0.12F, 0.12F}
        };
        for (int i = 0; i < 4; i++) {
            PartDefinition pod = body.addOrReplaceChild("thruster_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 42)
                            .addBox(-1.25F, 0.0F, -1.25F, 2.5F, 3.0F, 2.5F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(
                            thrusterOffsets[i][0], thrusterOffsets[i][1], thrusterOffsets[i][2],
                            thrusterOffsets[i][3], 0.0F, thrusterOffsets[i][4]
                    ));

            // Outer translucent orange-red plasma sheath
            pod.addOrReplaceChild("flame_outer",
                    CubeListBuilder.create()
                            .texOffs(10, 42)
                            .addBox(-1.1F, 3.0F, -1.1F, 2.2F, 4.0F, 2.2F, CubeDeformation.NONE),
                    PartPose.ZERO);

            // Inner bright white-yellow-orange core tapering down
            pod.addOrReplaceChild("flame_core",
                    CubeListBuilder.create()
                            .texOffs(10, 49)
                            .addBox(-0.6F, 3.0F, -0.6F, 1.2F, 6.0F, 1.2F, CubeDeformation.NONE),
                    PartPose.ZERO);
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float hover = Mth.sin(ageInTicks * 0.18F) * 1.1F;
        this.body.y = -13.0F + hover;
        this.body.xRot = entity.isCharging() ? 0.30F : 0.08F * limbSwingAmount;

        float drillSpeed = entity.isCharging() ? 0.85F : 0.18F;
        this.drillGroup.zRot = ageInTicks * drillSpeed;

        this.radarDish.yRot = Mth.sin(ageInTicks * 0.05F) * 0.9F;

        for (int i = 0; i < 4; i++) {
            float flickerOuter = 0.85F + Mth.sin(ageInTicks * 0.95F + i * 1.7F) * 0.22F;
            float flickerCore = 0.80F + Mth.cos(ageInTicks * 1.15F + i * 1.3F) * 0.30F;
            this.flameOuters[i].yScale = flickerOuter;
            this.flameCores[i].yScale = flickerCore;
        }
    }
}
