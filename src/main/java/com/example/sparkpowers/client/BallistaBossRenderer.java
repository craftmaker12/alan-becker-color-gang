package com.example.sparkpowers.client;

import com.example.sparkpowers.SparkPowers;
import com.example.sparkpowers.entity.BallistaBossEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class BallistaBossRenderer extends BipedEntityRenderer<BallistaBossEntity, BipedEntityModel<BallistaBossEntity>> {
    private static final Identifier TEX = SparkPowers.id("textures/entity/ballista.png");

    public BallistaBossRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.6f);
    }

    @Override
    public Identifier getTexture(BallistaBossEntity entity) {
        return TEX;
    }
}
