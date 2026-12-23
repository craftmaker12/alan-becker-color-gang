/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.effect.StatusEffectInstance
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.Item$Settings
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.SwordItem
 *  net.minecraft.item.ToolMaterial
 *  net.minecraft.item.ToolMaterials
 *  net.minecraft.world.World
 *  net.minecraft.particle.DustParticleEffect
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.server.world.ServerWorld
 *  org.joml.Vector3f
 */
package com.example.sparkpowers.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.world.World;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import org.joml.Vector3f;

public class ViraBladeItem
extends SwordItem {
    private static final DustParticleEffect RED = new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 1.4f);

    public ViraBladeItem(Item.Settings settings) {
        super((ToolMaterial)ToolMaterials.NETHERITE, 7, -2.2f, settings);
    }

    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
        World class_19372 = target.getWorld();
        if (class_19372 instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld)class_19372;
            sw.spawnParticles((ParticleEffect)RED, target.getX(), target.getY() + 1.0, target.getZ(), 15, 0.3, 0.5, 0.3, 0.0);
        }
        return super.postHit(stack, target, attacker);
    }
}

