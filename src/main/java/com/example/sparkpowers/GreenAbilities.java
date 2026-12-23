package com.example.sparkpowers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class GreenAbilities {
    public static class GreenState {
        public int charge = 0;
        public int overdriveTicks = 0;
        public int cooldown = 0;
    }

    private static final Map<UUID, GreenState> STATES = new HashMap<>();

    public static GreenState get(ServerPlayerEntity p) {
        return STATES.computeIfAbsent(p.getUuid(), id -> new GreenState());
    }

    public static int use(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        GreenState st = get(p);

        if (st.overdriveTicks <= 0 && (p.getPitch() < -55f || st.charge >= 100)) {
            if (st.cooldown > 0) {
                p.sendMessage(Text.literal("Bass Drop CD: " + (st.cooldown / 20) + "s"), true);
                return 8;
            }
            st.charge = 0;
            st.overdriveTicks = 360; // 18s
            p.getAbilities().allowFlying = true;
            p.sendAbilitiesUpdate();
            w.spawnParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 1.2, p.getZ(), 35, 1.5, 1.2, 1.5, 0.2);
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.PLAYERS, 1.5f, 0.6f);
            p.sendMessage(Text.literal("GREEN: BASS DROP OVERDRIVE (18s)!"), true);
            return 14;
        }

        Vec3d dir = p.getRotationVector().normalize();
        if (st.overdriveTicks > 0) {
            // Mega Sonic Boom Ring (26 damage AoE)
            Vec3d c = p.getPos();
            Box box = new Box(c.x - 7.5, c.y - 3.0, c.z - 7.5, c.x + 7.5, c.y + 4.5, c.z + 7.5);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 26.0f);
                Vec3d push = le.getPos().subtract(c).normalize();
                le.addVelocity(push.x * 3.0, 1.3, push.z * 3.0);
                le.velocityModified = true;
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
            }
            w.spawnParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 1.2, c.z, 3, 1.5, 0.5, 1.5, 0.0);
            w.spawnParticles(ParticleTypes.NOTE, c.x, c.y + 1.0, c.z, 40, 2.8, 1.2, 2.8, 0.2);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.2f, 1.1f);
            p.sendMessage(Text.literal("MEGA BASS DROP! (" + (st.overdriveTicks / 20) + "s)"), true);
            return 16;
        }

        if (p.isSneaking()) {
            // Parkour Dash & Pull Combo
            p.addVelocity(dir.x * 1.8, 0.85, dir.z * 1.8);
            p.velocityModified = true;
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 3));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 100, 2));
            Vec3d c = p.getEyePos().add(dir.multiply(5.0));
            Box box = new Box(c.x - 4.5, c.y - 3.0, c.z - 4.5, c.x + 4.5, c.y + 3.0, c.z + 4.5);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 16.0f);
                Vec3d pull = p.getPos().subtract(le.getPos()).normalize();
                le.addVelocity(pull.x * 1.8, 0.5, pull.z * 1.8);
                le.velocityModified = true;
            }
            w.spawnParticles(ParticleTypes.NOTE, c.x, c.y, c.z, 20, 1.2, 0.8, 1.2, 0.2);
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(), SoundCategory.PLAYERS, 1.3f, 1.4f);
            st.charge = Math.min(100, st.charge + 35);
            p.sendMessage(Text.literal("GREEN: PARKOUR PULL! (" + st.charge + "%)"), true);
            return 16;
        }

        // Note Block Sonic Wave
        Vec3d start = p.getEyePos();
        for (double d = 1.5; d <= 10.0; d += 1.5) {
            Vec3d pt = start.add(dir.multiply(d));
            w.spawnParticles(ParticleTypes.SONIC_BOOM, pt.x, pt.y, pt.z, 1, 0.1, 0.1, 0.1, 0.0);
            w.spawnParticles(ParticleTypes.NOTE, pt.x, pt.y, pt.z, 4, 0.4, 0.4, 0.4, 0.2);
            Box b = new Box(pt.x - 2.2, pt.y - 2.2, pt.z - 2.2, pt.x + 2.2, pt.y + 2.2, pt.z + 2.2);
            for (Entity e : w.getOtherEntities(p, b, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 20.0f);
                le.addVelocity(dir.x * 2.6, 0.85, dir.z * 2.6);
                le.velocityModified = true;
            }
        }
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.9f, 1.4f);
        st.charge = Math.min(100, st.charge + 35);
        p.sendMessage(Text.literal("GREEN: SONIC WAVE! (" + st.charge + "%)"), true);
        return 14;
    }

    public static void tickAll(MinecraftServer srv) {
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            GreenState st = STATES.get(p.getUuid());
            if (st == null) continue;
            if (st.cooldown > 0) st.cooldown--;
            if (st.overdriveTicks > 0) {
                st.overdriveTicks--;
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 3, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 2, false, false));
                if (!p.getAbilities().allowFlying) {
                    p.getAbilities().allowFlying = true;
                    p.sendAbilitiesUpdate();
                }
                if (st.overdriveTicks == 0) {
                    st.cooldown = 260;
                    if (!p.isCreative() && !p.isSpectator()) {
                        p.getAbilities().allowFlying = false;
                        p.getAbilities().flying = false;
                        p.sendAbilitiesUpdate();
                    }
                    p.sendMessage(Text.literal("Bass Drop Overdrive ended."), true);
                }
            }
        }
    }
}
