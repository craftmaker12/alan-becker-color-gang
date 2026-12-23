/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.util.TypedActionResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.projectile.ProjectileUtil
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$Settings
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.Box
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.particle.ParticleTypes
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.server.world.ServerWorld
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.util.hit.EntityHitResult
 */
package com.example.sparkpowers.item;

import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.EntityHitResult;

public class AlanCursorItem
extends Item {
    public AlanCursorItem(Item.Settings s) {
        super(s);
    }

    public TypedActionResult<ItemStack> use(World w, PlayerEntity u, Hand h) {
        if (w instanceof ServerWorld) {
            Vec3d d;
            Vec3d end;
            ServerWorld sw = (ServerWorld)w;
            Vec3d st = u.getEyePos();
            EntityHitResult hit = ProjectileUtil.raycast((Entity)u, (Vec3d)st, (Vec3d)(end = st.add((d = u.getRotationVec(1.0f)).multiply(25.0))), (Box)new Box(st, end).expand(1.5), e -> e instanceof LivingEntity && e.isAlive(), (double)st.squaredDistanceTo(end));
            if (hit != null) {
                Entity t = hit.getEntity();
                if (u.isSneaking()) {
                    t.damage(u.getDamageSources().playerAttack(u), 12.0f);
                    t.addVelocity(d.x * 2.5, 1.0, d.z * 2.5);
                } else {
                    t.teleport(st.x + d.x * 4.0, st.y + d.y * 4.0, st.z + d.z * 4.0);
                    t.setVelocity(Vec3d.ZERO);
                }
                sw.spawnParticles((ParticleEffect)ParticleTypes.END_ROD, t.getX(), t.getY() + 1.0, t.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
                sw.playSound(null, u.getBlockPos(), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 1.0f, 1.5f);
            }
            u.getItemCooldownManager().set((Item)this, 8);
        }
        return TypedActionResult.success(u.getStackInHand(h), (boolean)w.isClient);
    }
}

