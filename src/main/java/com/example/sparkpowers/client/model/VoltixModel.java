/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.entity.model.EntityModelLayer
 *  net.minecraft.client.model.ModelTransform
 *  net.minecraft.client.model.ModelPartBuilder
 *  net.minecraft.client.model.TexturedModelData
 *  net.minecraft.client.model.ModelData
 *  net.minecraft.client.model.ModelPartData
 *  net.minecraft.client.render.entity.model.EntityModel
 *  net.minecraft.client.model.ModelPart
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 */
package com.example.sparkpowers.client.model;

import com.example.sparkpowers.SparkPowers;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class VoltixModel
extends EntityModel<AbstractClientPlayerEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(SparkPowers.id("voltix"), "main");
    private final ModelPart head;
    private final ModelPart awakenedEyes;
    private final ModelPart crown;
    private final ModelPart solidHead;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart viraband;
    private final ModelPart viraBlade;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    public boolean awakened;
    public boolean remoteFlying;
    public boolean isDarkLord;
    public boolean isRed;
    public boolean isYellow;
    public boolean isBlue;
    public boolean isGreen;
    private static final ModelPart CURSOR_3D = com.example.sparkpowers.YellowAbilities.createCursor3DPart();
    private static final ModelPart HEROBRINE_EYES = com.example.sparkpowers.RedAbilities.createHerobrineEyesPart();
    private static final ModelPart RED_HEAD = com.example.sparkpowers.RedAbilities.createRedHeadPart();
    public boolean isAgent;
    public boolean isKing;

    public VoltixModel(ModelPart root) {
        this.head = root.getChild("head");
        this.awakenedEyes = this.head.getChild("awakened_eyes");
        this.crown = this.head.getChild("crown");
        this.solidHead = root.getChild("solid_head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.viraband = this.rightArm.getChild("viraband");
        this.viraBlade = this.viraband.getChild("vira_blade");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5f, -2.0f, -1.0f, 7.0f, 2.0f, 2.0f).uv(0, 4).cuboid(-3.5f, -10.0f, -1.0f, 7.0f, 2.0f, 2.0f).uv(0, 8).cuboid(-4.5f, -8.5f, -1.0f, 2.0f, 7.0f, 2.0f).uv(8, 8).cuboid(2.5f, -8.5f, -1.0f, 2.0f, 7.0f, 2.0f), ModelTransform.NONE);
        head.addChild("awakened_eyes", ModelPartBuilder.create().uv(40, 0).cuboid(-2.0f, -7.0f, -0.5f, 4.0f, 2.0f, 1.0f), ModelTransform.NONE);
        head.addChild("crown", ModelPartBuilder.create().uv(40, 0).cuboid(-3.5f, -12.0f, -1.5f, 7.0f, 2.0f, 3.0f).uv(40, 0).cuboid(-3.5f, -14.0f, -1.5f, 1.5f, 2.0f, 3.0f).uv(40, 0).cuboid(-0.75f, -14.0f, -1.5f, 1.5f, 2.0f, 3.0f).uv(40, 0).cuboid(2.0f, -14.0f, -1.5f, 1.5f, 2.0f, 3.0f), ModelTransform.NONE);
        ModelPartData sHead = root.addChild("solid_head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5f, -9.0f, -3.5f, 7.0f, 7.0f, 7.0f), ModelTransform.NONE);
        sHead.addChild("shades", ModelPartBuilder.create().uv(40, 0).cuboid(-3.8f, -6.5f, -4.0f, 7.6f, 2.0f, 1.0f), ModelTransform.NONE);
        root.addChild("body", ModelPartBuilder.create().uv(0, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f), ModelTransform.NONE);
        ModelPartData rArm = root.addChild("right_arm", ModelPartBuilder.create().uv(8, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 11.0f, 2.0f), ModelTransform.pivot((float)-2.2f, (float)1.0f, (float)0.0f));
        ModelPartData band = rArm.addChild("viraband", ModelPartBuilder.create().uv(40, 0).cuboid(-1.5f, 7.5f, -1.5f, 3.0f, 2.0f, 3.0f), ModelTransform.NONE);
        band.addChild("vira_blade", ModelPartBuilder.create().uv(40, 0).cuboid(-0.5f, 9.5f, -7.0f, 1.0f, 2.0f, 11.0f), ModelTransform.NONE);
        root.addChild("left_arm", ModelPartBuilder.create().uv(16, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 11.0f, 2.0f), ModelTransform.pivot((float)2.2f, (float)1.0f, (float)0.0f));
        root.addChild("right_leg", ModelPartBuilder.create().uv(24, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f), ModelTransform.pivot((float)-1.4f, (float)12.0f, (float)0.0f));
        root.addChild("left_leg", ModelPartBuilder.create().uv(32, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f), ModelTransform.pivot((float)1.4f, (float)12.0f, (float)0.0f));
        return TexturedModelData.of((ModelData)data, (int)64, (int)64);
    }

    public void setAngles(AbstractClientPlayerEntity p, float la, float ld, float pr, float hy, float hp) {
        boolean fl = this.remoteFlying || p.getAbilities().flying || p.isFallFlying();
        this.head.yaw = this.solidHead.yaw = hy * ((float)Math.PI / 180);
        this.head.pitch = this.solidHead.pitch = hp * ((float)Math.PI / 180);
        float sw = la * 0.6662f;
        float am = Math.min(ld, 1.0f);
        float cos = MathHelper.cos((float)sw) * am;
        float flut = MathHelper.sin((float)(pr * 0.2f)) * 0.08f;
        this.rightArm.pitch = p.handSwinging ? -1.4f : (fl ? 0.7f + flut : -cos);
        this.leftArm.pitch = fl ? 0.7f - flut : cos;
        this.rightArm.roll = fl ? 0.38f + flut : 0.14f + MathHelper.cos((float)(pr * 0.09f)) * 0.04f;
        this.leftArm.roll = -this.rightArm.roll;
        this.rightLeg.pitch = fl ? 0.3f + flut : cos * 1.4f;
        this.leftLeg.pitch = fl ? 0.45f - flut : -cos * 1.4f;
        this.rightLeg.roll = 0.08f;
        this.leftLeg.roll = -0.08f;
        this.viraband.visible = this.isDarkLord;
        this.viraBlade.visible = this.isDarkLord && (p.handSwinging || p.getMainHandStack().isOf(SparkPowers.VIRA_BLADE));
        boolean cursorForm = this.isYellow && this.awakened;
        this.body.visible = !cursorForm;
        this.rightArm.visible = !cursorForm;
        this.leftArm.visible = !cursorForm;
        this.rightLeg.visible = !cursorForm;
        this.leftLeg.visible = !cursorForm;
        if (cursorForm) {
            CURSOR_3D.pivotY = 2.0F + (float)Math.sin(pr * 0.18F) * 2.5F;
            CURSOR_3D.yaw = (float)Math.sin(pr * 0.12F) * 0.25F;
            CURSOR_3D.pitch = (float)Math.cos(pr * 0.15F) * 0.2F;
        }
        if (p.handSwinging && !p.getMainHandStack().isOf(SparkPowers.SELECTOR)) {
            float swing = (float)Math.sin(p.handSwingProgress * Math.PI);
            this.rightArm.pitch -= swing * 1.45F;
            this.leftArm.pitch += swing * 0.75F;
            this.rightLeg.pitch -= swing * 1.15F;
            this.leftLeg.pitch += swing * 0.55F;
            this.body.pitch += swing * 0.25F;
        } else if (p.isSprinting()) {
            this.body.pitch += 0.28F;
            this.rightArm.pitch += 0.35F;
            this.leftArm.pitch += 0.35F;
        }
    }

    public void render(MatrixStack m, VertexConsumer v, int l, int o, float r, float g, float b, float a) {
        this.awakenedEyes.visible = false;
        this.viraband.visible = false;
        this.crown.visible = this.isKing;
                if (this.isYellow && this.awakened) {
            this.body.visible = false;
            this.rightArm.visible = false;
            this.leftArm.visible = false;
            this.rightLeg.visible = false;
            this.leftLeg.visible = false;
        } else {
            this.body.visible = true;
            this.rightArm.visible = true;
            this.leftArm.visible = true;
            this.rightLeg.visible = true;
            this.leftLeg.visible = true;
        }
                boolean cursorFormNow = this.isYellow && this.awakened;
        this.body.visible = !cursorFormNow;
        this.rightArm.visible = !cursorFormNow;
        this.leftArm.visible = !cursorFormNow;
        this.rightLeg.visible = !cursorFormNow;
        this.leftLeg.visible = !cursorFormNow;
        this.head.visible = true;
        this.solidHead.visible = true;
        if (this.isAgent) {
            this.solidHead.render(m, v, l, o, r, g, b, a);
        } else {
            if (this.isYellow && this.awakened) { this.head.visible = false; this.solidHead.visible = false; CURSOR_3D.render(m, v, 0xF000F0, o, 1.0F, 1.0F, 1.0F, 1.0F); } else if (this.isRed || this.isYellow || this.isBlue || this.isGreen) { RED_HEAD.render(m, v, l, o, r, g, b, a); if (this.isRed && this.awakened) { HEROBRINE_EYES.render(m, v, 0xF000F0, o, 1.0F, 1.0F, 1.0F, 1.0F); } } else
        this.head.render(m, v, l, o, r, g, b, a);
            if (this.awakened) {
                this.awakenedEyes.visible = true;
                m.push();
                this.head.rotate(m);
                this.awakenedEyes.render(m, v, 0xF000F0, o, r, g, b, a);
                m.pop();
            }
        }
        this.body.render(m, v, l, o, r, g, b, a);
        this.rightArm.render(m, v, l, o, r, g, b, a);
        if (this.isDarkLord) {
            this.viraband.visible = true;
            m.push();
            this.rightArm.rotate(m);
            this.viraband.render(m, v, 0xF000F0, o, r, g, b, a);
            m.pop();
        }
        this.leftArm.render(m, v, l, o, r, g, b, a);
        this.rightLeg.render(m, v, l, o, r, g, b, a);
        this.leftLeg.render(m, v, l, o, r, g, b, a);
}

}
