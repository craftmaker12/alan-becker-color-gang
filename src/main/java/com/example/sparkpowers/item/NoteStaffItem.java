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

public class NoteStaffItem extends Item {
    public NoteStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity p && world instanceof ServerWorld w) {
            Vec3d dir = p.getRotationVector().normalize();
            if (p.isSneaking()) {
                // Spinning Note Block Shockwave (24 damage AoE)
                Vec3d c = p.getPos();
                Box box = new Box(c.x - 6.0, c.y - 2.5, c.z - 6.0, c.x + 6.0, c.y + 3.5, c.z + 6.0);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 24.0f);
                    Vec3d push = le.getPos().subtract(c).normalize();
                    le.addVelocity(push.x * 2.8, 1.2, push.z * 2.8);
                    le.velocityModified = true;
                    le.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
                }
                w.spawnParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 1.0, c.z, 2, 1.0, 0.3, 1.0, 0.0);
                w.spawnParticles(ParticleTypes.NOTE, c.x, c.y + 1.0, c.z, 35, 2.2, 1.0, 2.2, 0.25);
                w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.PLAYERS, 1.5f, 0.7f);
                p.sendMessage(Text.literal("NOTE STAFF: SPIN SHOCKWAVE!"), true);
                p.getItemCooldownManager().set(this, 18);
            } else {
                // Martial Arts Dash Strike (20 damage)
                p.addVelocity(dir.x * 1.6, 0.45, dir.z * 1.6);
                p.velocityModified = true;
                Vec3d t = p.getEyePos().add(dir.multiply(3.5));
                Box box = new Box(t.x - 3.2, t.y - 2.2, t.z - 3.2, t.x + 3.2, t.y + 2.2, t.z + 3.2);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 20.0f);
                    le.addVelocity(dir.x * 2.8, 0.85, dir.z * 2.8);
                    le.velocityModified = true;
                }
                w.spawnParticles(ParticleTypes.SWEEP_ATTACK, t.x, t.y, t.z, 4, 0.6, 0.4, 0.6, 0.0);
                w.spawnParticles(ParticleTypes.NOTE, t.x, t.y, t.z, 18, 0.8, 0.6, 0.8, 0.2);
                w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(), SoundCategory.PLAYERS, 1.4f, 1.3f);
                p.sendMessage(Text.literal("NOTE STAFF: MARTIAL STRIKE!"), true);
                p.getItemCooldownManager().set(this, 12);
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
