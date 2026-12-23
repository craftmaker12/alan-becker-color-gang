package com.example.sparkpowers.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class IconStaffItem extends Item {
    public IconStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity p && world instanceof ServerWorld w) {
            Vec3d dir = p.getRotationVector().normalize();
            if (p.isSneaking()) {
                // Black Hole Icon Beam (30 damage line)
                Vec3d start = p.getEyePos();
                for (double d = 1.5; d <= 14.0; d += 1.0) {
                    Vec3d pt = start.add(dir.multiply(d));
                    w.spawnParticles(ParticleTypes.DRAGON_BREATH, pt.x, pt.y, pt.z, 5, 0.25, 0.25, 0.25, 0.03);
                    w.spawnParticles(ParticleTypes.PORTAL, pt.x, pt.y, pt.z, 8, 0.35, 0.35, 0.35, 0.15);
                    Box b = new Box(pt.x - 2.0, pt.y - 2.0, pt.z - 2.0, pt.x + 2.0, pt.y + 2.0, pt.z + 2.0);
                    for (Entity e : w.getOtherEntities(p, b, en -> en instanceof LivingEntity && en.isAlive())) {
                        LivingEntity le = (LivingEntity) e;
                        le.damage(w.getDamageSources().playerAttack(p), 30.0f);
                        le.addVelocity(dir.x * 2.8, 0.9, dir.z * 2.8);
                        le.velocityModified = true;
                        le.setOnFireFor(5);
                    }
                }
                w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.2f, 0.7f);
                p.sendMessage(Text.literal("ICON STAFF: BLACK HOLE BEAM!"), true);
                p.getItemCooldownManager().set(this, 24);
            } else {
                // Minecraft Icon Block Blast (24 damage + vortex)
                Vec3d t = p.getEyePos().add(dir.multiply(6.0));
                Box box = new Box(t.x - 5.5, t.y - 3.5, t.z - 5.5, t.x + 5.5, t.y + 4.0, t.z + 5.5);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 24.0f);
                    Vec3d push = le.getPos().subtract(t).normalize();
                    le.addVelocity(push.x * 2.2, 1.2, push.z * 2.2);
                    le.velocityModified = true;
                    le.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
                }
                w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, t.x, t.y, t.z, 1, 0.4, 0.4, 0.4, 0.0);
                w.spawnParticles(ParticleTypes.PORTAL, t.x, t.y, t.z, 40, 1.8, 1.2, 1.8, 0.25);
                w.spawnParticles(ParticleTypes.FLAME, t.x, t.y, t.z, 25, 1.2, 0.8, 1.2, 0.1);
                w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.2f, 0.9f);
                p.sendMessage(Text.literal("ICON STAFF: BLOCK BLAST!"), true);
                p.getItemCooldownManager().set(this, 16);
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
