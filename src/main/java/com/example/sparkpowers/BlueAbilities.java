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

public class BlueAbilities {
    public static class BlueState {
        public int charge = 0;
        public int overdriveTicks = 0;
        public int cooldown = 0;
    }

    private static final Map<UUID, BlueState> STATES = new HashMap<>();

    public static BlueState get(ServerPlayerEntity p) {
        return STATES.computeIfAbsent(p.getUuid(), id -> new BlueState());
    }

    public static int use(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        BlueState st = get(p);

        if (st.overdriveTicks <= 0 && (p.getPitch() < -55f || st.charge >= 100)) {
            if (st.cooldown > 0) {
                p.sendMessage(Text.literal("Potion Overdrive CD: " + (st.cooldown / 20) + "s"), true);
                return 8;
            }
            st.charge = 0;
            st.overdriveTicks = 360; // 18s
            p.getAbilities().allowFlying = true;
            p.sendAbilitiesUpdate();
            w.spawnParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1.0, p.getZ(), 45, 1.0, 1.2, 1.0, 0.12);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, SoundCategory.PLAYERS, 1.1f, 1.2f);
            p.sendMessage(Text.literal("BLUE: POTION OVERDRIVE (18s)!"), true);
            return 14;
        }

        Vec3d dir = p.getRotationVector().normalize();
        if (st.overdriveTicks > 0) {
            Vec3d t = p.getEyePos().add(dir.multiply(7.5));
            Box box = new Box(t.x - 5.5, t.y - 3.5, t.z - 5.5, t.x + 5.5, t.y + 4.0, t.z + 5.5);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 24.0f);
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 140, 2));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 140, 2));
                le.addVelocity(dir.x * 2.0, 0.9, dir.z * 2.0);
                le.velocityModified = true;
            }
            w.spawnParticles(ParticleTypes.WITCH, t.x, t.y, t.z, 40, 1.8, 1.2, 1.8, 0.12);
            w.spawnParticles(ParticleTypes.DRAGON_BREATH, t.x, t.y, t.z, 30, 1.5, 1.0, 1.5, 0.08);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.PLAYERS, 1.3f, 0.9f);
            p.sendMessage(Text.literal("TOXIC BARRAGE! (" + (st.overdriveTicks / 20) + "s)"), true);
            return 14;
        }

        if (p.isSneaking()) {
            // Instant Overdose Heal & Speed
            p.setHealth(p.getMaxHealth());
            p.clearStatusEffects();
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 2));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 2));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 2));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 1));
            w.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.0, p.getZ(), 25, 0.8, 1.0, 0.8, 0.08);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.6f);
            st.charge = Math.min(100, st.charge + 35);
            p.sendMessage(Text.literal("BLUE: OVERDOSE HEAL! (" + st.charge + "%)"), true);
            return 22;
        }

        // Fast Splash Potion Volley
        Vec3d pos = p.getEyePos().add(dir.multiply(5.5));
        Box box = new Box(pos.x - 4.2, pos.y - 3.0, pos.z - 4.2, pos.x + 4.2, pos.y + 3.0, pos.z + 4.2);
        for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
            LivingEntity le = (LivingEntity) e;
            le.damage(w.getDamageSources().playerAttack(p), 18.0f);
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 2));
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
            le.addVelocity(dir.x * 1.8, 0.65, dir.z * 1.8);
            le.velocityModified = true;
        }
        w.spawnParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 30, 1.3, 1.0, 1.3, 0.1);
        w.spawnParticles(ParticleTypes.SPLASH, pos.x, pos.y, pos.z, 30, 1.3, 1.0, 1.3, 0.2);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.PLAYERS, 1.2f, 1.2f);
        st.charge = Math.min(100, st.charge + 35);
        p.sendMessage(Text.literal("BLUE: SPLASH VOLLEY! (" + st.charge + "%)"), true);
        return 14;
    }

    public static void tickAll(MinecraftServer srv) {
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            BlueState st = STATES.get(p.getUuid());
            if (st == null) continue;
            if (st.cooldown > 0) st.cooldown--;
            if (st.overdriveTicks > 0) {
                st.overdriveTicks--;
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 3, false, false));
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
                    p.sendMessage(Text.literal("Potion Overdrive ended."), true);
                }
            }
        }
    }
}
