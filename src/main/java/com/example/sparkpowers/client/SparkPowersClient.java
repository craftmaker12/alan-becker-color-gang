/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
 *  net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.render.entity.model.EntityModelLayer
 *  net.minecraft.client.render.entity.SpiderEntityRenderer
 */
package com.example.sparkpowers.client;

import com.example.sparkpowers.PowerType;
import com.example.sparkpowers.Powers;
import com.example.sparkpowers.SparkPowers;
import com.example.sparkpowers.client.ClientPowers;
import com.example.sparkpowers.client.model.VoltixModel;
import com.example.sparkpowers.entity.GlitchSpiderEntity;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.SpiderEntityRenderer;

public class SparkPowersClient
implements ClientModInitializer {
    private static final Identifier TEX = SparkPowers.id("textures/entity/glitch_spider.png");

    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SparkPowers.BALLISTA_BOSS, BallistaBossRenderer::new);
        EntityModelLayerRegistry.registerModelLayer((EntityModelLayer)VoltixModel.LAYER, VoltixModel::getTexturedModelData);
        EntityRendererRegistry.register(SparkPowers.GLITCH_SPIDER, ctx -> new SpiderEntityRenderer<GlitchSpiderEntity>(ctx){

            public Identifier getTexture(GlitchSpiderEntity e) {
                return TEX;
            }
        });
        ClientPlayNetworking.registerGlobalReceiver((Identifier)Powers.SYNC, (c, h, b, s) -> {
            UUID u = b.readUuid();
            PowerType t = (PowerType)b.readEnumConstant(PowerType.class);
            boolean a = b.readBoolean();
            boolean f = b.readBoolean();
            c.execute(() -> ClientPowers.PLAYERS.put(u, new ClientPowers.Info(t, a, f)));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> ClientPowers.PLAYERS.clear());
    }
}

