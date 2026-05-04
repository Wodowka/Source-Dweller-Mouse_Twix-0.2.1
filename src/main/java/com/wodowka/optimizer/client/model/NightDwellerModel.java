package com.wodowka.optimizer.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.entity.NightDweller;
import net.minecraft.client.model.EntityModel;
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

public class NightDwellerModel extends EntityModel<NightDweller> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(WodowkaOptimizer.MOD_ID, "night_dweller"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart teeth;
    private final ModelPart torso;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tail;
    private final ModelPart leftClaws;
    private final ModelPart rightClaws;
    private final ModelPart backSpines;
    private final ModelPart ribs;
    private final ModelPart whiskers;

    public NightDwellerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.teeth = root.getChild("teeth");
        this.torso = root.getChild("torso");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tail = root.getChild("tail");
        this.leftClaws = root.getChild("left_claws");
        this.rightClaws = root.getChild("right_claws");
        this.backSpines = root.getChild("back_spines");
        this.ribs = root.getChild("ribs");
        this.whiskers = root.getChild("whiskers");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.0F, -17.0F, -3.0F, 10.0F, 18.0F, 5.0F, new CubeDeformation(0.2F))
                .texOffs(30, 20).addBox(-3.0F, -20.0F, -2.5F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 60).addBox(-6.0F, -13.0F, -1.0F, 1.0F, 12.0F, 2.0F)
                .texOffs(6, 60).addBox(5.0F, -13.0F, -1.0F, 1.0F, 12.0F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.5F, 8.0F, 8.0F, 8.0F)
                .texOffs(32, 0).addBox(-8.0F, -11.0F, -1.0F, 5.0F, 9.0F, 2.0F)
                .texOffs(44, 0).addBox(3.0F, -11.0F, -1.0F, 5.0F, 9.0F, 2.0F)
                .texOffs(24, 0).addBox(-2.0F, -5.0F, -8.5F, 4.0F, 3.0F, 4.0F)
                .texOffs(50, 12).addBox(-1.5F, -9.0F, -5.0F, 3.0F, 2.0F, 2.0F)
                .texOffs(58, 12).addBox(-3.5F, -3.0F, -8.0F, 1.0F, 1.0F, 3.0F)
                .texOffs(58, 16).addBox(2.5F, -3.0F, -8.0F, 1.0F, 1.0F, 3.0F)
                .texOffs(60, 0).addBox(-3.5F, -8.5F, -5.2F, 1.0F, 1.0F, 1.0F)
                .texOffs(64, 0).addBox(2.5F, -8.5F, -5.2F, 1.0F, 1.0F, 1.0F)
                .texOffs(66, 12).addBox(-4.4F, -6.5F, -4.8F, 1.0F, 4.0F, 1.0F)
                .texOffs(70, 12).addBox(3.4F, -6.5F, -4.8F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, -10.0F, -0.5F));

        root.addOrReplaceChild("teeth", CubeListBuilder.create()
                .texOffs(24, 6).addBox(-2.5F, -2.0F, -7.8F, 5.0F, 2.0F, 1.0F)
                .texOffs(24, 9).addBox(-3.0F, 0.0F, -7.9F, 1.0F, 3.0F, 1.0F)
                .texOffs(28, 9).addBox(2.0F, 0.0F, -7.9F, 1.0F, 3.0F, 1.0F)
                .texOffs(32, 9).addBox(-0.5F, 0.0F, -8.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(36, 16).addBox(-1.8F, 0.0F, -8.1F, 1.0F, 2.0F, 1.0F)
                .texOffs(40, 16).addBox(0.8F, 0.0F, -8.1F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -12.0F, -0.5F));

        root.addOrReplaceChild("whiskers", CubeListBuilder.create()
                .texOffs(36, 8).addBox(-8.0F, -1.0F, -8.0F, 6.0F, 1.0F, 1.0F)
                .texOffs(36, 10).addBox(2.0F, -1.0F, -8.0F, 6.0F, 1.0F, 1.0F)
                .texOffs(36, 12).addBox(-9.0F, 1.0F, -7.0F, 7.0F, 1.0F, 1.0F)
                .texOffs(36, 14).addBox(2.0F, 1.0F, -7.0F, 7.0F, 1.0F, 1.0F)
                .texOffs(36, 18).addBox(-7.0F, 2.5F, -7.5F, 5.0F, 1.0F, 1.0F)
                .texOffs(48, 18).addBox(2.0F, 2.5F, -7.5F, 5.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, -12.0F, -0.5F));

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 28).addBox(-1.0F, -2.0F, -1.5F, 4.0F, 21.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(56, 24).addBox(-0.5F, 18.0F, -2.0F, 3.0F, 5.0F, 5.0F),
                PartPose.offset(5.0F, -7.0F, 0.0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 28).mirror().addBox(-3.0F, -2.0F, -1.5F, 4.0F, 21.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(56, 24).mirror().addBox(-2.5F, 18.0F, -2.0F, 3.0F, 5.0F, 5.0F),
                PartPose.offset(-5.0F, -7.0F, 0.0F));

        root.addOrReplaceChild("left_claws", CubeListBuilder.create()
                .texOffs(56, 34).addBox(-1.3F, 17.2F, -3.8F, 1.0F, 4.0F, 1.0F)
                .texOffs(60, 34).addBox(0.5F, 17.6F, -4.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(52, 34).addBox(2.0F, 17.1F, -3.6F, 1.0F, 3.5F, 1.0F)
                .texOffs(68, 34).addBox(-0.1F, 18.0F, -4.3F, 1.0F, 3.2F, 1.0F),
                PartPose.offset(5.0F, -7.0F, 0.0F));

        root.addOrReplaceChild("right_claws", CubeListBuilder.create()
                .texOffs(56, 34).mirror().addBox(0.3F, 17.2F, -3.8F, 1.0F, 4.0F, 1.0F)
                .texOffs(60, 34).mirror().addBox(-1.5F, 17.6F, -4.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(52, 34).mirror().addBox(-3.0F, 17.1F, -3.6F, 1.0F, 3.5F, 1.0F)
                .texOffs(68, 34).mirror().addBox(-0.9F, 18.0F, -4.3F, 1.0F, 3.2F, 1.0F),
                PartPose.offset(-5.0F, -7.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-1.5F, 0.0F, -1.5F, 4.0F, 16.0F, 4.0F)
                .texOffs(16, 50).addBox(-2.0F, 14.5F, -4.0F, 5.0F, 2.0F, 5.0F)
                .texOffs(36, 52).addBox(-2.5F, 15.0F, -6.0F, 1.0F, 2.0F, 3.0F)
                .texOffs(40, 52).addBox(0.0F, 15.0F, -6.4F, 1.0F, 2.0F, 3.0F)
                .texOffs(44, 52).addBox(2.2F, 15.0F, -6.0F, 1.0F, 2.0F, 3.0F),
                PartPose.offset(2.0F, 8.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 39).mirror().addBox(-2.5F, 0.0F, -1.5F, 4.0F, 16.0F, 4.0F)
                .texOffs(16, 50).mirror().addBox(-3.0F, 14.5F, -4.0F, 5.0F, 2.0F, 5.0F)
                .texOffs(36, 52).mirror().addBox(1.5F, 15.0F, -6.0F, 1.0F, 2.0F, 3.0F)
                .texOffs(40, 52).mirror().addBox(-1.0F, 15.0F, -6.4F, 1.0F, 2.0F, 3.0F)
                .texOffs(44, 52).mirror().addBox(-3.2F, 15.0F, -6.0F, 1.0F, 2.0F, 3.0F),
                PartPose.offset(-2.0F, 8.0F, 0.0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(18, 40).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 23.0F, new CubeDeformation(-0.15F))
                .texOffs(18, 62).addBox(-0.5F, -0.5F, 22.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 2.0F, 0.45F, 0.0F, 0.0F));

        root.addOrReplaceChild("back_spines", CubeListBuilder.create()
                .texOffs(52, 42).addBox(-1.0F, -18.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(52, 42).addBox(-1.0F, -12.0F, 2.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(52, 42).addBox(-1.0F, -6.0F, 2.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        root.addOrReplaceChild("ribs", CubeListBuilder.create()
                .texOffs(12, 60).addBox(-4.5F, -13.0F, -4.0F, 9.0F, 1.0F, 1.0F)
                .texOffs(12, 62).addBox(-4.0F, -9.5F, -4.2F, 8.0F, 1.0F, 1.0F)
                .texOffs(12, 64).addBox(-3.2F, -6.0F, -4.1F, 6.4F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        return LayerDefinition.create(mesh, 80, 80);
    }

    @Override
    public void setupAnim(NightDweller entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        resetPose();

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        float walk = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        this.leftLeg.xRot = -walk * 0.75F;
        this.rightLeg.xRot = walk * 0.75F;
        this.leftArm.xRot = walk * 0.45F - 0.25F;
        this.rightArm.xRot = -walk * 0.45F - 0.25F;

        int state = entity.getAnimationState();
        this.teeth.visible = state == NightDweller.ANIMATION_TEETH
                || state == NightDweller.ANIMATION_ATTACK
                || state == NightDweller.ANIMATION_SHIELD_BREAK
                || state == NightDweller.ANIMATION_ROAR
                || state == NightDweller.ANIMATION_LEAP
                || state == NightDweller.ANIMATION_HISS
                || state == NightDweller.ANIMATION_FAKEOUT
                || state == NightDweller.ANIMATION_POUNCE_READY
                || state == NightDweller.ANIMATION_FINAL_FORM
                || state == NightDweller.ANIMATION_CLAW_SWIPE
                || state == NightDweller.ANIMATION_STARE
                || state == NightDweller.ANIMATION_HEAVY_SWING;
        this.tail.yRot = Mth.sin(ageInTicks * 0.18F) * 0.25F;
        this.whiskers.yRot = this.head.yRot + Mth.sin(ageInTicks * 0.32F) * 0.05F;
        this.whiskers.xRot = this.head.xRot * 0.65F;

        if (state == NightDweller.ANIMATION_EMERGE) {
            float emerge = Mth.clamp((entity.tickCount + ageInTicks) / 70.0F, 0.0F, 1.0F);
            this.root.y = 22.0F - emerge * 22.0F;
            this.head.xRot = -0.6F + emerge * 0.25F;
            this.leftArm.xRot = -1.9F;
            this.rightArm.xRot = -1.9F;
            this.leftClaws.xRot = this.leftArm.xRot;
            this.rightClaws.xRot = this.rightArm.xRot;
        } else if (state == NightDweller.ANIMATION_NOTICE) {
            this.torso.xRot = -0.18F;
            this.head.xRot = -0.55F + Mth.sin(ageInTicks * 0.45F) * 0.08F;
            this.leftArm.xRot = -1.15F;
            this.rightArm.xRot = -1.15F;
            this.leftArm.zRot = -0.35F;
            this.rightArm.zRot = 0.35F;
        } else if (state == NightDweller.ANIMATION_TEETH) {
            this.torso.xRot = -0.28F;
            this.head.xRot = -0.7F + Mth.sin(ageInTicks * 0.55F) * 0.09F;
            this.teeth.xRot = 0.45F;
            this.leftArm.xRot = -1.35F;
            this.rightArm.xRot = -1.35F;
            this.leftArm.zRot = -0.55F;
            this.rightArm.zRot = 0.55F;
            this.whiskers.zRot = Mth.sin(ageInTicks * 0.9F) * 0.12F;
        } else if (state == NightDweller.ANIMATION_ATTACK) {
            float strike = Mth.sin(ageInTicks * 0.9F);
            this.leftArm.xRot = -1.65F + strike * 0.28F;
            this.rightArm.xRot = -1.65F - strike * 0.28F;
            this.torso.xRot = 0.12F;
            this.head.xRot = 0.05F;
            this.teeth.xRot = 0.35F + Mth.abs(strike) * 0.25F;
            this.leftClaws.xRot = this.leftArm.xRot;
            this.rightClaws.xRot = this.rightArm.xRot;
        } else if (state == NightDweller.ANIMATION_DIG) {
            float dig = Mth.sin(ageInTicks * 1.6F);
            this.torso.xRot = 0.55F;
            this.head.xRot = 0.45F;
            this.leftArm.xRot = -1.35F + dig * 0.7F;
            this.rightArm.xRot = -1.35F - dig * 0.7F;
            this.leftLeg.xRot = -0.45F;
            this.rightLeg.xRot = -0.45F;
            this.leftClaws.xRot = this.leftArm.xRot;
            this.rightClaws.xRot = this.rightArm.xRot;
        } else if (state == NightDweller.ANIMATION_CLIMB) {
            float climb = Mth.sin(ageInTicks * 0.9F);
            this.torso.xRot = 0.35F;
            this.head.xRot = -0.35F;
            this.leftArm.xRot = -2.35F + climb * 0.35F;
            this.rightArm.xRot = -2.35F - climb * 0.35F;
            this.leftLeg.xRot = 0.75F - climb * 0.35F;
            this.rightLeg.xRot = 0.75F + climb * 0.35F;
            this.leftClaws.xRot = this.leftArm.xRot;
            this.rightClaws.xRot = this.rightArm.xRot;
        } else if (state == NightDweller.ANIMATION_STALK) {
            float twitch = Mth.sin(ageInTicks * 1.25F) * 0.12F;
            this.root.y = 3.0F;
            this.torso.xRot = 0.65F;
            this.head.xRot = -0.35F + twitch;
            this.leftArm.xRot = -0.85F;
            this.rightArm.xRot = -0.85F;
            this.leftLeg.xRot = 0.35F;
            this.rightLeg.xRot = 0.35F;
            this.tail.xRot = 0.05F;
            this.tail.yRot = Mth.sin(ageInTicks * 0.65F) * 0.55F;
        } else if (state == NightDweller.ANIMATION_LEAP) {
            float pulse = Mth.sin(ageInTicks * 0.7F) * 0.08F;
            this.root.y = 1.0F;
            this.torso.xRot = 0.32F + pulse;
            this.head.xRot = -0.32F;
            this.teeth.xRot = 0.38F;
            this.leftArm.xRot = -1.35F;
            this.rightArm.xRot = -1.35F;
            this.leftLeg.xRot = 0.36F;
            this.rightLeg.xRot = 0.36F;
            this.tail.xRot = 0.12F;
        } else if (state == NightDweller.ANIMATION_HURT) {
            float flinch = Mth.sin(ageInTicks * 1.8F) * 0.25F;
            this.root.y = 1.5F;
            this.torso.zRot = flinch;
            this.head.zRot = -flinch;
            this.leftArm.xRot = -0.6F;
            this.rightArm.xRot = -0.6F;
        } else if (state == NightDweller.ANIMATION_ROAR) {
            this.root.y = -1.0F;
            this.torso.xRot = -0.35F;
            this.head.xRot = -0.95F;
            this.teeth.xRot = 0.9F;
            this.leftArm.xRot = -1.9F;
            this.rightArm.xRot = -1.9F;
            this.leftArm.zRot = -0.85F;
            this.rightArm.zRot = 0.85F;
        } else if (state == NightDweller.ANIMATION_SHIELD_BREAK) {
            this.torso.xRot = 0.35F;
            this.head.xRot = 0.1F;
            this.leftArm.xRot = -2.65F;
            this.rightArm.xRot = -2.65F;
            this.leftArm.zRot = -0.2F;
            this.rightArm.zRot = 0.2F;
        } else if (state == NightDweller.ANIMATION_HISS) {
            float shake = Mth.sin(ageInTicks * 2.2F) * 0.08F;
            this.torso.xRot = -0.18F;
            this.head.xRot = -0.82F;
            this.head.zRot = shake;
            this.teeth.xRot = 0.75F;
            this.leftArm.xRot = -1.25F;
            this.rightArm.xRot = -1.25F;
            this.whiskers.zRot = Mth.sin(ageInTicks * 1.8F) * 0.25F;
        } else if (state == NightDweller.ANIMATION_LISTEN) {
            float twitch = Mth.sin(ageInTicks * 1.1F) * 0.1F;
            this.root.y = 1.0F;
            this.torso.xRot = 0.18F;
            this.head.yRot += twitch;
            this.head.xRot = -0.2F;
            this.leftArm.xRot = -0.7F;
            this.rightArm.xRot = -0.7F;
            this.tail.yRot = Mth.sin(ageInTicks * 0.4F) * 0.12F;
        } else if (state == NightDweller.ANIMATION_FAKEOUT) {
            float snap = Mth.sin(ageInTicks * 1.7F);
            this.root.y = Mth.abs(snap) * 1.5F;
            this.torso.zRot = snap * 0.22F;
            this.head.zRot = -snap * 0.28F;
            this.leftArm.xRot = -1.65F;
            this.rightArm.xRot = -0.45F;
            this.leftArm.zRot = -0.75F;
            this.rightArm.zRot = 0.25F;
            this.teeth.xRot = 0.55F;
        } else if (state == NightDweller.ANIMATION_BURROW) {
            float rake = Mth.sin(ageInTicks * 2.4F);
            this.root.y = 5.0F;
            this.torso.xRot = 0.9F;
            this.head.xRot = 0.35F;
            this.leftArm.xRot = -1.9F + rake * 0.85F;
            this.rightArm.xRot = -1.9F - rake * 0.85F;
            this.leftLeg.xRot = -0.25F;
            this.rightLeg.xRot = -0.25F;
            this.tail.xRot = -0.2F;
        } else if (state == NightDweller.ANIMATION_POUNCE_READY) {
            float pulse = Mth.sin(ageInTicks * 1.2F) * 0.06F;
            this.root.y = 2.0F;
            this.torso.xRot = 0.52F + pulse;
            this.head.xRot = -0.44F;
            this.teeth.xRot = 0.48F;
            this.leftArm.xRot = -1.1F;
            this.rightArm.xRot = -1.1F;
            this.leftLeg.xRot = 0.48F;
            this.rightLeg.xRot = 0.48F;
            this.tail.yRot = Mth.sin(ageInTicks * 0.95F) * 0.4F;
        } else if (state == NightDweller.ANIMATION_WATCH) {
            float still = Mth.sin(ageInTicks * 0.35F) * 0.03F;
            this.root.y = 0.5F;
            this.torso.xRot = -0.08F;
            this.head.xRot = -0.48F + still;
            this.leftArm.xRot = -0.95F;
            this.rightArm.xRot = -0.95F;
            this.whiskers.yRot += Mth.sin(ageInTicks * 0.65F) * 0.08F;
        } else if (state == NightDweller.ANIMATION_SNIFF) {
            float sniff = Mth.sin(ageInTicks * 2.0F) * 0.08F;
            this.root.y = 2.0F;
            this.torso.xRot = 0.35F;
            this.head.xRot = 0.25F + sniff;
            this.whiskers.xRot = 0.35F + sniff;
            this.leftArm.xRot = -0.55F;
            this.rightArm.xRot = -0.55F;
        } else if (state == NightDweller.ANIMATION_CIRCLE) {
            float sway = Mth.sin(ageInTicks * 1.5F);
            this.torso.zRot = sway * 0.28F;
            this.head.zRot = -sway * 0.25F;
            this.head.xRot = -0.45F;
            this.leftArm.xRot = -1.2F + sway * 0.2F;
            this.rightArm.xRot = -1.2F - sway * 0.2F;
            this.tail.yRot = sway * 0.65F;
        } else if (state == NightDweller.ANIMATION_VANISH) {
            float curl = Mth.sin(ageInTicks * 1.9F) * 0.16F;
            this.root.y = 7.0F;
            this.torso.xRot = 1.05F;
            this.head.xRot = 0.75F + curl;
            this.leftArm.xRot = -2.15F;
            this.rightArm.xRot = -2.15F;
            this.tail.xRot = -0.35F;
        } else if (state == NightDweller.ANIMATION_FINAL_FORM) {
            float rage = Mth.sin(ageInTicks * 2.5F) * 0.12F;
            this.root.y = -2.0F;
            this.torso.xRot = -0.42F;
            this.torso.zRot = rage;
            this.head.xRot = -1.05F;
            this.teeth.xRot = 1.05F;
            this.leftArm.xRot = -2.15F;
            this.rightArm.xRot = -2.15F;
            this.leftArm.zRot = -1.0F;
            this.rightArm.zRot = 1.0F;
            this.whiskers.zRot = Mth.sin(ageInTicks * 2.1F) * 0.35F;
        } else if (state == NightDweller.ANIMATION_BED_CRAWL) {
            this.root.y = 8.0F;
            this.torso.xRot = 1.15F;
            this.head.xRot = -0.1F;
            this.leftArm.xRot = -1.75F;
            this.rightArm.xRot = -1.75F;
            this.leftLeg.xRot = 1.05F;
            this.rightLeg.xRot = 1.05F;
        } else if (state == NightDweller.ANIMATION_CLAW_SWIPE) {
            float swipe = Mth.sin(ageInTicks * 1.8F);
            this.torso.zRot = swipe * 0.18F;
            this.head.xRot = -0.15F;
            this.leftArm.xRot = -2.3F + swipe * 0.65F;
            this.rightArm.xRot = -1.25F - swipe * 0.35F;
            this.leftArm.zRot = -0.55F;
            this.rightArm.zRot = 0.35F;
            this.teeth.xRot = 0.38F;
        } else if (state == NightDweller.ANIMATION_STARE) {
            float pulse = Mth.sin(ageInTicks * 0.9F) * 0.04F;
            this.root.y = -0.5F;
            this.torso.xRot = -0.12F;
            this.head.xRot = -0.72F + pulse;
            this.teeth.xRot = 0.25F;
            this.leftArm.xRot = -1.05F;
            this.rightArm.xRot = -1.05F;
            this.whiskers.yRot += Mth.sin(ageInTicks * 1.2F) * 0.16F;
        } else if (state == NightDweller.ANIMATION_DODGE) {
            float lean = Mth.sin(ageInTicks * 1.4F) * 0.16F;
            this.root.y = 1.0F;
            this.torso.zRot = 0.42F + lean;
            this.head.zRot = -0.25F - lean;
            this.head.xRot = -0.28F;
            this.leftArm.xRot = -0.9F;
            this.rightArm.xRot = -1.45F;
            this.tail.yRot = -0.55F;
        } else if (state == NightDweller.ANIMATION_HEAVY_SWING) {
            float smash = Mth.sin(ageInTicks * 1.5F);
            this.root.y = -1.0F;
            this.torso.xRot = 0.22F;
            this.head.xRot = -0.22F;
            this.teeth.xRot = 0.62F;
            this.leftArm.xRot = -2.55F + smash * 0.45F;
            this.rightArm.xRot = -2.4F - smash * 0.35F;
            this.leftArm.zRot = -0.42F;
            this.rightArm.zRot = 0.42F;
            this.leftLeg.xRot = 0.18F;
            this.rightLeg.xRot = -0.18F;
        }

        this.teeth.xRot += this.head.xRot * 0.85F;
        this.teeth.yRot = this.head.yRot;
        this.teeth.zRot += this.head.zRot;
        this.leftClaws.xRot = this.leftArm.xRot;
        this.leftClaws.zRot = this.leftArm.zRot;
        this.rightClaws.xRot = this.rightArm.xRot;
        this.rightClaws.zRot = this.rightArm.zRot;
        this.backSpines.xRot = this.torso.xRot * 0.6F;
        this.ribs.xRot = this.torso.xRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void resetPose() {
        this.root.y = 0.0F;
        this.head.xRot = 0.0F;
        this.head.yRot = 0.0F;
        this.head.zRot = 0.0F;
        this.teeth.xRot = 0.0F;
        this.teeth.yRot = 0.0F;
        this.teeth.zRot = 0.0F;
        this.teeth.visible = false;
        this.whiskers.xRot = 0.0F;
        this.whiskers.yRot = 0.0F;
        this.whiskers.zRot = 0.0F;
        this.torso.xRot = 0.0F;
        this.torso.zRot = 0.0F;
        this.leftArm.xRot = -0.25F;
        this.leftArm.zRot = 0.0F;
        this.rightArm.xRot = -0.25F;
        this.rightArm.zRot = 0.0F;
        this.leftLeg.xRot = 0.0F;
        this.rightLeg.xRot = 0.0F;
        this.tail.xRot = 0.45F;
        this.tail.yRot = 0.0F;
        this.backSpines.xRot = 0.0F;
        this.ribs.xRot = 0.0F;
        this.leftClaws.xRot = 0.0F;
        this.leftClaws.zRot = 0.0F;
        this.rightClaws.xRot = 0.0F;
        this.rightClaws.zRot = 0.0F;
    }
}
