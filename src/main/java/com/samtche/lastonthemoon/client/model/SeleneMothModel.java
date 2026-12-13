package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.entity.SeleneMothEntity;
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
 * 64x64 voxel model for the Selene Moth with 4 out-of-phase crystalline wings,
 * plumed antennae, compound eyes, and 3 pairs of tucked legs.
 */
public class SeleneMothModel<T extends SeleneMothEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "selene_moth"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart abdomen;
    private final ModelPart head;
    private final ModelPart forewingLeft;
    private final ModelPart forewingRight;
    private final ModelPart hindwingLeft;
    private final ModelPart hindwingRight;

    public SeleneMothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.abdomen = this.body.getChild("abdomen");
        this.head = this.body.getChild("head");
        this.forewingLeft = this.body.getChild("forewing_left");
        this.forewingRight = this.body.getChild("forewing_right");
        this.hindwingLeft = this.body.getChild("hindwing_left");
        this.hindwingRight = this.body.getChild("hindwing_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -3.0F, -3.5F, 6.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        body.addOrReplaceChild("abdomen",
                CubeListBuilder.create()
                        .texOffs(0, 14)
                        .addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.5F, 3.5F, -0.22F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 0)
                        .addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -0.5F, -3.5F));

        head.addOrReplaceChild("left_antenna",
                CubeListBuilder.create()
                        .texOffs(26, 9)
                        .addBox(0.0F, -4.0F, -3.0F, 1.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.5F, -2.0F, -2.0F, 0.4363F, 0.22F, 0.25F));

        head.addOrReplaceChild("right_antenna",
                CubeListBuilder.create()
                        .texOffs(26, 9).mirror()
                        .addBox(-1.0F, -4.0F, -3.0F, 1.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.5F, -2.0F, -2.0F, 0.4363F, -0.22F, -0.25F));

        body.addOrReplaceChild("forewing_left",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(0.0F, 0.0F, -2.5F, 14.0F, 0.0F, 10.0F, CubeDeformation.NONE)
                        .texOffs(0, 48)
                        .addBox(0.0F, -0.5F, -2.5F, 14.0F, 1.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.0F, -2.9F, -1.5F, 0.0F, -0.15F, 0.0F));

        body.addOrReplaceChild("forewing_right",
                CubeListBuilder.create()
                        .texOffs(0, 26).mirror()
                        .addBox(-14.0F, 0.0F, -2.5F, 14.0F, 0.0F, 10.0F, CubeDeformation.NONE)
                        .texOffs(0, 48).mirror()
                        .addBox(-14.0F, -0.5F, -2.5F, 14.0F, 1.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.0F, -2.9F, -1.5F, 0.0F, 0.15F, 0.0F));

        body.addOrReplaceChild("hindwing_left",
                CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(0.0F, 0.0F, -1.0F, 11.0F, 0.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.0F, 0.5F, 3.2F, 0.0F, -0.35F, 0.0F));

        body.addOrReplaceChild("hindwing_right",
                CubeListBuilder.create()
                        .texOffs(0, 38).mirror()
                        .addBox(-11.0F, 0.0F, -1.0F, 11.0F, 0.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.0F, 0.5F, 3.2F, 0.0F, 0.35F, 0.0F));

        // 3 pairs of tucked legs
        body.addOrReplaceChild("front_legs",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(1.5F, 0.0F, -2.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(44, 0).addBox(-2.5F, 0.0F, -2.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.35F, 0.0F, 0.0F));

        body.addOrReplaceChild("mid_legs",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(1.5F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(44, 0).addBox(-2.5F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.45F, 0.0F, 0.0F));

        body.addOrReplaceChild("hind_legs",
                CubeListBuilder.create()
                        .texOffs(44, 0).addBox(1.5F, 0.0F, 2.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(44, 0).addBox(-2.5F, 0.0F, 2.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.55F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;

        float flap = entity.getWingFlapAngle(ageInTicks);
        float hindFlap = Mth.sin((ageInTicks * (entity.onGround() ? 0.08F : 0.65F)) - 0.20F)
                * (entity.onGround() ? 0.03F : 0.32F);

        this.forewingLeft.zRot = -0.32F - flap;
        this.forewingRight.zRot = 0.32F + flap;
        this.hindwingLeft.zRot = 0.12F - hindFlap;
        this.hindwingRight.zRot = -0.12F + hindFlap;

        this.abdomen.xRot = -0.22F + Mth.cos(ageInTicks * 0.2F) * 0.06F;
        this.body.y = 18.0F + Mth.sin(ageInTicks * 0.16F) * 0.8F;
    }
}
