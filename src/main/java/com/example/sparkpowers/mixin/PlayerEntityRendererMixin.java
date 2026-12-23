/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.VertexConsumerProvider
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.util.math.RotationAxis
 *  net.minecraft.client.render.entity.LivingEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.sparkpowers.mixin;

import com.example.sparkpowers.PowerType;
import com.example.sparkpowers.SparkPowers;
import com.example.sparkpowers.client.ClientPowers;
import com.example.sparkpowers.client.model.VoltixModel;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityRenderer.class})
public abstract class PlayerEntityRendererMixin {
    @Unique
    private VoltixModel sparkpowers$model;

    @Inject(method={"render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void sparkpowers$render(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        ClientPowers.Info info = ClientPowers.PLAYERS.get(player.getUuid());
        if (info == null || info.type() == PowerType.NONE) {
            return;
        }
        ci.cancel();
        if (player.isInvisible() || player.isSpectator()) {
            return;
        }
        if (this.sparkpowers$model == null) {
            this.sparkpowers$model = new VoltixModel(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(VoltixModel.LAYER));
        }
        String name = switch (info.type()) {
            case PYRRA -> "pyrra";
            case UMBREX -> "umbrex";
            case RED -> "red";
            case YELLOW -> "yellow";
            case BLUE -> "blue";
            case GREEN -> "green";
            case VICTIM -> "victim";
            case AGENT -> "agent";
            case KING -> "king";
            default -> "voltix";
        };
        Identifier texture = SparkPowers.id("textures/entity/" + name + ".png");
        float bodyYaw = MathHelper.lerpAngleDegrees((float)tickDelta, (float)player.prevBodyYaw, (float)player.bodyYaw);
        float headYaw = MathHelper.lerpAngleDegrees((float)tickDelta, (float)player.prevHeadYaw, (float)player.headYaw);
        float pitch = MathHelper.lerp((float)tickDelta, (float)player.prevPitch, (float)player.getPitch());
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        matrices.scale(-0.9375f, -0.9375f, 0.9375f);
        matrices.translate(0.0f, -1.501f, 0.0f);
        this.sparkpowers$model.awakened = info.awakened();
        this.sparkpowers$model.isDarkLord = info.type() == PowerType.UMBREX;
        this.sparkpowers$model.isRed = info.type() == PowerType.RED;
        this.sparkpowers$model.isYellow = info.type() == PowerType.YELLOW;
        this.sparkpowers$model.isRed = info.type() == PowerType.RED;
        this.sparkpowers$model.isBlue = info.type() == PowerType.BLUE;
        this.sparkpowers$model.isGreen = info.type() == PowerType.GREEN;
        this.sparkpowers$model.isKing = info.type() == PowerType.KING;
        this.sparkpowers$model.isAgent = info.type() == PowerType.AGENT;
        this.sparkpowers$model.remoteFlying = info.flying();
        this.sparkpowers$model.setAngles(player, player.limbAnimator.getPos(tickDelta), player.limbAnimator.getSpeed(tickDelta), (float)player.age + tickDelta, MathHelper.wrapDegrees((float)(headYaw - bodyYaw)), pitch);
        VertexConsumer vertices = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull((Identifier)texture));
        this.sparkpowers$model.render(matrices, vertices, light, LivingEntityRenderer.getOverlay((LivingEntity)player, (float)0.0f), 1.0f, 1.0f, 1.0f, 1.0f);
        matrices.pop();
    }
}

