package com.example.sparkpowers.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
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

public class CommandStaffItem extends Item {
    public CommandStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity p && world instanceof ServerWorld w) {
            Vec3d dir = p.getRotationVector().normalize();
            if (p.isSneaking()) {
                // Command Lightning Ring (28 damage AoE)
                Vec3d c = p.getPos();
                for (int i = 0; i < 4; i++) {
                    double ang = i * (Math.PI / 2.0);
                    double lx = c.x + Math.cos(ang) * 4.0;
                    double lz = c.z + Math.sin(ang) * 4.0;
                    LightningEntity b = EntityType.LIGHTNING_BOLT.create(w);
                    if (b != null) {
                        b.refreshPositionAfterTeleport(lx, c.y, lz);
                        b.setCosmetic(true);
                        w.spawnEntity(b);
                    }
                }
                Box box = new Box(c.x - 6.5, c.y - 3.0, c.z - 6.5, c.x + 6.5, c.y + 4.5, c.z + 6.5);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 28.0f);
                    Vec3d push = le.getPos().subtract(c).normalize();
                    le.addVelocity(push.x * 2.8, 1.5, push.z * 2.8);
                    le.velocityModified = true;
                    le.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
                }
                w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 2, 0.5, 0.5, 0.5, 0.0);
                w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1.0, c.z, 45, 2.5, 1.0, 2.5, 0.15);
                w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.1f, 1.3f);
                p.sendMessage(Text.literal("COMMAND STAFF: LIGHTNING RING!"), true);
                p.getItemCooldownManager().set(this, 24);
            } else {
                // Command Blast (22 damage + massive knockback)
                Vec3d t = p.getEyePos().add(dir.multiply(7.0));
                Box box = new Box(t.x - 4.5, t.y - 3.0, t.z - 4.5, t.x + 4.5, t.y + 3.5, t.z + 4.5);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 22.0f);
                    le.addVelocity(dir.x * 2.8, 0.9, dir.z * 2.8);
                    le.velocityModified = true;
                    le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 3));
                }
                w.spawnParticles(ParticleTypes.END_ROD, t.x, t.y, t.z, 25, 1.0, 0.8, 1.0, 0.1);
                w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, t.x, t.y, t.z, 35, 1.5, 1.0, 1.5, 0.14);
                w.spawnParticles(ParticleTypes.ENCHANT, t.x, t.y, t.z, 25, 1.0, 1.0, 1.0, 0.3);
                w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.4f, 1.6f);
                p.sendMessage(Text.literal("COMMAND STAFF: BLAST!"), true);
                p.getItemCooldownManager().set(this, 14);
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
