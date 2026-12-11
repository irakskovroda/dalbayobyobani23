package com.isaacmod.client.model;

import com.isaacmod.client.renderer.IsaacRenderState;
import com.isaacmod.entity.IsaacEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

public class IsaacEntityModel extends EntityModel<IsaacRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    private final ModelPart rightHorn;
    private final ModelPart leftHorn;
    private final ModelPart halo;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart glasses;
    private final ModelPart techVisor;
    private final ModelPart crown;
    private final ModelPart onionSprout;
    private final ModelPart catEars;
    private final ModelPart scorpionTail;
    private final ModelPart spiderLegs;

    public IsaacEntityModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");

        this.rightHorn = this.head.getChild("right_horn");
        this.leftHorn = this.head.getChild("left_horn");
        this.halo = this.head.getChild("halo");
        this.glasses = this.head.getChild("glasses");
        this.techVisor = this.head.getChild("tech_visor");
        this.crown = this.head.getChild("crown");
        this.onionSprout = this.head.getChild("onion_sprout");
        this.catEars = this.head.getChild("cat_ears");

        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.scorpionTail = this.body.getChild("scorpion_tail");
        this.spiderLegs = this.body.getChild("spider_legs");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 10.0f, 10.0f, Dilation.NONE)
                        .uv(40, 0).cuboid(-6.0f, -6.5f, -1.5f, 1.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(46, 0).cuboid(5.0f, -6.5f, -1.5f, 1.0f, 3.0f, 2.0f, Dilation.NONE),
                ModelTransform.origin(0.0f, 12.0f, 0.0f));

        // Brimstone / Pentagram horns
        head.addChild("right_horn",
                ModelPartBuilder.create()
                        .uv(40, 8).cuboid(-4.5f, -13.0f, -2.0f, 2.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(48, 8).cuboid(-5.0f, -14.5f, -1.5f, 1.5f, 2.0f, 1.5f, Dilation.NONE),
                ModelTransform.NONE);
        head.addChild("left_horn",
                ModelPartBuilder.create()
                        .uv(40, 8).cuboid(2.5f, -13.0f, -2.0f, 2.0f, 3.0f, 2.0f, Dilation.NONE)
                        .uv(48, 8).cuboid(3.5f, -14.5f, -1.5f, 1.5f, 2.0f, 1.5f, Dilation.NONE),
                ModelTransform.NONE);

        // Sacred Heart / Holy Mantle Halo
        head.addChild("halo",
                ModelPartBuilder.create()
                        .uv(36, 18).cuboid(-4.0f, -13.5f, -4.0f, 8.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 18).cuboid(-4.0f, -13.5f, 3.0f, 8.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 20).cuboid(-4.0f, -13.5f, -3.0f, 1.0f, 1.0f, 6.0f, Dilation.NONE)
                        .uv(36, 20).cuboid(3.0f, -13.5f, -3.0f, 1.0f, 1.0f, 6.0f, Dilation.NONE),
                ModelTransform.NONE);

        // 20/20 Glasses
        head.addChild("glasses",
                ModelPartBuilder.create()
                        .uv(0, 40).cuboid(-4.5f, -6.5f, -5.6f, 3.5f, 2.5f, 0.6f, Dilation.NONE)
                        .uv(0, 40).cuboid(1.0f, -6.5f, -5.6f, 3.5f, 2.5f, 0.6f, Dilation.NONE)
                        .uv(0, 44).cuboid(-1.0f, -6.0f, -5.5f, 2.0f, 1.0f, 0.5f, Dilation.NONE),
                ModelTransform.NONE);

        // Technology Visor
        head.addChild("tech_visor",
                ModelPartBuilder.create()
                        .uv(16, 40).cuboid(-4.5f, -6.5f, -5.5f, 4.5f, 2.5f, 1.0f, Dilation.NONE),
                ModelTransform.NONE);

        // Crown of Light
        head.addChild("crown",
                ModelPartBuilder.create()
                        .uv(28, 40).cuboid(-3.5f, -12.0f, -3.5f, 7.0f, 2.0f, 7.0f, Dilation.NONE)
                        .uv(28, 40).cuboid(-1.0f, -13.5f, -3.5f, 2.0f, 1.5f, 1.0f, Dilation.NONE),
                ModelTransform.NONE);

        // Sad Onion Sprout
        head.addChild("onion_sprout",
                ModelPartBuilder.create()
                        .uv(0, 48).cuboid(-0.5f, -13.0f, -0.5f, 1.0f, 3.0f, 1.0f, Dilation.NONE)
                        .uv(0, 48).cuboid(-2.0f, -13.5f, -0.5f, 2.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(0, 48).cuboid(0.5f, -13.0f, -0.5f, 2.0f, 1.0f, 1.0f, Dilation.NONE),
                ModelTransform.NONE);

        // Cricket's Head Cat Ears
        head.addChild("cat_ears",
                ModelPartBuilder.create()
                        .uv(10, 48).cuboid(-4.5f, -12.5f, -1.0f, 2.0f, 2.5f, 1.5f, Dilation.NONE)
                        .uv(10, 48).cuboid(2.5f, -12.5f, -1.0f, 2.0f, 2.5f, 1.5f, Dilation.NONE),
                ModelTransform.NONE);

        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create()
                        .uv(0, 20).cuboid(-3.0f, 0.0f, -2.0f, 6.0f, 6.0f, 4.0f, Dilation.NONE),
                ModelTransform.origin(0.0f, 12.0f, 0.0f));

        body.addChild("right_wing",
                ModelPartBuilder.create()
                        .uv(36, 30).cuboid(-7.0f, -1.0f, 0.0f, 6.0f, 5.0f, 1.0f, Dilation.NONE),
                ModelTransform.of(-2.5f, 1.5f, 2.2f, 0.0f, 0.35f, 0.0f));

        body.addChild("left_wing",
                ModelPartBuilder.create()
                        .uv(36, 30).cuboid(1.0f, -1.0f, 0.0f, 6.0f, 5.0f, 1.0f, Dilation.NONE),
                ModelTransform.of(2.5f, 1.5f, 2.2f, 0.0f, -0.35f, 0.0f));

        body.addChild("scorpion_tail",
                ModelPartBuilder.create()
                        .uv(20, 48).cuboid(-1.0f, -1.0f, 2.0f, 2.0f, 2.0f, 4.0f, Dilation.NONE)
                        .uv(20, 48).cuboid(-1.0f, -4.0f, 5.0f, 2.0f, 4.0f, 2.0f, Dilation.NONE),
                ModelTransform.origin(0.0f, 4.0f, 0.0f));

        body.addChild("spider_legs",
                ModelPartBuilder.create()
                        .uv(36, 50).cuboid(-6.0f, 1.0f, 1.5f, 3.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 50).cuboid(3.0f, 1.0f, 1.5f, 3.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 50).cuboid(-6.0f, 3.5f, 1.5f, 3.0f, 1.0f, 1.0f, Dilation.NONE)
                        .uv(36, 50).cuboid(3.0f, 3.5f, 1.5f, 3.0f, 1.0f, 1.0f, Dilation.NONE),
                ModelTransform.NONE);

        root.addChild("right_arm",
                ModelPartBuilder.create().uv(20, 20).cuboid(-2.0f, 0.0f, -1.0f, 2.0f, 5.5f, 2.0f, Dilation.NONE),
                ModelTransform.origin(-3.0f, 12.2f, 0.0f));
        root.addChild("left_arm",
                ModelPartBuilder.create().uv(28, 20).cuboid(0.0f, 0.0f, -1.0f, 2.0f, 5.5f, 2.0f, Dilation.NONE),
                ModelTransform.origin(3.0f, 12.2f, 0.0f));
        root.addChild("right_leg",
                ModelPartBuilder.create().uv(0, 30).cuboid(-1.2f, 0.0f, -1.0f, 2.4f, 6.0f, 2.2f, Dilation.NONE),
                ModelTransform.origin(-1.6f, 18.0f, 0.0f));
        root.addChild("left_leg",
                ModelPartBuilder.create().uv(10, 30).cuboid(-1.2f, 0.0f, -1.0f, 2.4f, 6.0f, 2.2f, Dilation.NONE),
                ModelTransform.origin(1.6f, 18.0f, 0.0f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    private boolean has(IsaacRenderState state, int flag) {
        return (state.costumeFlags & flag) != 0;
    }

    @Override
    public void setAngles(IsaacRenderState state) {
        super.setAngles(state);

        // Toggle 3D costumes
        boolean demon = has(state, IsaacEntity.FLAG_BRIMSTONE) || has(state, IsaacEntity.FLAG_PENTAGRAM);
        boolean wings = has(state, IsaacEntity.FLAG_BRIMSTONE) || has(state, IsaacEntity.FLAG_HOLY_MANTLE);
        this.rightHorn.visible = demon;
        this.leftHorn.visible = demon;
        this.rightWing.visible = wings;
        this.leftWing.visible = wings;
        this.halo.visible = has(state, IsaacEntity.FLAG_SACRED_HEART) || has(state, IsaacEntity.FLAG_HOLY_MANTLE);
        this.glasses.visible = has(state, IsaacEntity.FLAG_TWENTY_TWENTY);
        this.techVisor.visible = has(state, IsaacEntity.FLAG_TECHNOLOGY);
        this.crown.visible = has(state, IsaacEntity.FLAG_CROWN_OF_LIGHT);
        this.onionSprout.visible = has(state, IsaacEntity.FLAG_SAD_ONION);
        this.catEars.visible = has(state, IsaacEntity.FLAG_CRICKETS_HEAD);
        this.scorpionTail.visible = has(state, IsaacEntity.FLAG_SCORPIO);
        this.spiderLegs.visible = has(state, IsaacEntity.FLAG_MUTANT_SPIDER);

        // Custom idle crying wobble + attack head recoil!
        float attackBob = state.attackTicks > 0 ? MathHelper.sin(state.attackTicks * 0.45f) * 0.25f : 0.0f;
        this.head.yaw = state.relativeHeadYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = state.pitch * ((float) Math.PI / 180.0f) - attackBob;
        this.head.roll = MathHelper.sin(state.age * 0.14f) * 0.05f;

        // Floating halo / crown bobbing
        float floatY = MathHelper.sin(state.age * 0.18f) * 0.45f;
        this.halo.originY = floatY;
        this.crown.originY = floatY * 0.5f;

        // Wing flapping
        float flap = MathHelper.sin(state.age * 0.35f) * 0.32f;
        this.rightWing.yaw = 0.35f + flap;
        this.leftWing.yaw = -0.35f - flap;

        // Scorpion tail sway
        this.scorpionTail.pitch = MathHelper.sin(state.age * 0.2f) * 0.15f;

        if (state.isSitting) {
            this.rightLeg.pitch = -1.35f;
            this.leftLeg.pitch = -1.35f;
            this.rightArm.pitch = -0.35f;
            this.leftArm.pitch = -0.35f;
        } else {
            float swing = state.limbSwingAnimationProgress;
            float amp = state.limbSwingAmplitude;
            this.rightLeg.pitch = MathHelper.cos(swing * 0.6662f) * 1.35f * amp;
            this.leftLeg.pitch = MathHelper.cos(swing * 0.6662f + (float) Math.PI) * 1.35f * amp;
            this.rightArm.pitch = MathHelper.cos(swing * 0.6662f + (float) Math.PI) * 1.1f * amp - attackBob;
            this.leftArm.pitch = MathHelper.cos(swing * 0.6662f) * 1.1f * amp - attackBob;
        }
    }
}
