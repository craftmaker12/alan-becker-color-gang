package com.example.sparkpowers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class YellowAbilities {
    public static class YellowState {
        public int charge = 0;
        public int bootTicks = 0;    // 3s computer coding animation (60 ticks)
        public int cursorTicks = 0;  // 20s Alan Cursor Mode (400 ticks)
        public int cooldown = 0;
    }

    private static final Map<UUID, YellowState> STATES = new HashMap<>();

    public static boolean isCursorActive(UUID id) {
        YellowState st = STATES.get(id);
        return st != null && st.cursorTicks > 0;
    }

    // 3D Alan Becker Mouse Cursor (floating arrow pointer)
    public static net.minecraft.client.model.ModelPart createCursor3DPart() {
        net.minecraft.client.model.ModelData md = new net.minecraft.client.model.ModelData();
        net.minecraft.client.model.ModelPartData root = md.getRoot();
        net.minecraft.client.model.ModelPartData c = root.addChild("cursor",
            net.minecraft.client.model.ModelPartBuilder.create()
                // Arrow head layers (angled classic pointer silhouette)
                .uv(0, 0).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F, net.minecraft.client.model.Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -8.0F, -1.0F, 4.0F, 2.0F, 2.0F, net.minecraft.client.model.Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -6.0F, -1.0F, 6.0F, 2.0F, 2.0F, net.minecraft.client.model.Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -4.0F, -1.0F, 8.0F, 2.0F, 2.0F, net.minecraft.client.model.Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -2.0F, -1.0F, 5.0F, 2.0F, 2.0F, net.minecraft.client.model.Dilation.NONE)
                // Tail/stem
                .uv(0, 0).cuboid(2.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, net.minecraft.client.model.Dilation.NONE),
            net.minecraft.client.model.ModelTransform.of(-2.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        return net.minecraft.client.model.TexturedModelData.of(md, 16, 16).createModel().getChild("cursor");
    }

    public static YellowState get(ServerPlayerEntity p) {
        return STATES.computeIfAbsent(p.getUuid(), id -> new YellowState());
    }

    public static void clear() {
        STATES.clear();
    }

    public static int use(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        YellowState st = get(p);

        // Start 3-second Computer Summon when looking up or at 100% charge
        if (st.cursorTicks <= 0 && st.bootTicks <= 0 && (p.getPitch() < -55f || st.charge >= 100)) {
            if (st.cooldown > 0) {
                p.sendMessage(Text.literal("Cursor Cooldown: " + (st.cooldown / 20) + "s"), true);
                return 8;
            }
            st.charge = 0;
            st.bootTicks = 60; // 3 seconds
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.1f, 1.5f);
            p.sendMessage(Text.literal("Yellow is coding... Alan Cursor in 3s!"), true);
            return 16;
        }

        // Still booting computer animation
        if (st.bootTicks > 0) {
            p.sendMessage(Text.literal("Summoning Alan Cursor... " + ((st.bootTicks + 19) / 20) + "s"), true);
            return 10;
        }

        // === ALAN CURSOR MODE (20s) ===
        if (st.cursorTicks > 0) {
            Vec3d dir = p.getRotationVector().normalize();
            if (p.isSneaking()) {
                // Command Delete Beam (14 blocks line)
                Vec3d start = p.getEyePos();
                for (double d = 1.5; d <= 14.0; d += 1.0) {
                    Vec3d pt = start.add(dir.multiply(d));
                    w.spawnParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 3, 0.15, 0.15, 0.15, 0.02);
                    w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y, pt.z, 4, 0.25, 0.25, 0.25, 0.05);
                    Box b = new Box(pt.x - 1.5, pt.y - 1.5, pt.z - 1.5, pt.x + 1.5, pt.y + 1.5, pt.z + 1.5);
                    for (Entity e : w.getOtherEntities(p, b, en -> en instanceof LivingEntity && en.isAlive())) {
                        LivingEntity le = (LivingEntity) e;
                        le.damage(w.getDamageSources().playerAttack(p), 18.0f);
                        le.addVelocity(dir.x * 2.4, 0.7, dir.z * 2.4);
                        le.velocityModified = true;
                        le.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
                    }
                }
                w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.9f, 1.5f);
                p.sendMessage(Text.literal("COMMAND DELETE BEAM!"), true);
                return 20;
            }

            // Cursor Grab & Slam AoE
            Vec3d t = p.getEyePos().add(dir.multiply(6.0));
            Box box = new Box(t.x - 5.0, t.y - 3.0, t.z - 5.0, t.x + 5.0, t.y + 3.5, t.z + 5.0);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 22.0f);
                le.addVelocity(0, 1.5, 0);
                le.velocityModified = true;
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 3));
            }
            w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, t.x, t.y, t.z, 35, 1.6, 1.0, 1.6, 0.12);
            w.spawnParticles(ParticleTypes.EXPLOSION, t.x, t.y, t.z, 4, 0.8, 0.5, 0.8, 0.05);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.1f, 1.4f);
            p.sendMessage(Text.literal("CURSOR SLAM! (" + (st.cursorTicks / 20) + "s)"), true);
            return 16;
        }

        // === NORMAL YELLOW ABILITIES ===
        if (p.isSneaking()) {
            // Redstone Trap (pulls nearby enemies in + weakens them)
            Vec3d center = p.getPos();
            Box box = new Box(center.x - 6.0, center.y - 2.5, center.z - 6.0, center.x + 6.0, center.y + 3.5, center.z + 6.0);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 14.0f);
                Vec3d pull = center.subtract(le.getPos()).normalize();
                le.addVelocity(pull.x * 1.4, 0.45, pull.z * 1.4);
                le.velocityModified = true;
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1));
            }
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 100, 1));
            w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.8, center.z, 35, 2.2, 0.6, 2.2, 0.08);
            w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT, SoundCategory.PLAYERS, 1.2f, 1.2f);
            st.charge = Math.min(100, st.charge + 40);
            p.sendMessage(Text.literal("REDSTONE TRAP! (Cursor: " + st.charge + "%)"), true);
            return 24;
        }

        // Command Block Pulse
        Vec3d dir = p.getRotationVector().normalize();
        Vec3d pos = p.getEyePos().add(dir.multiply(5.0));
        Box box = new Box(pos.x - 4.0, pos.y - 3.0, pos.z - 4.0, pos.x + 4.0, pos.y + 3.0, pos.z + 4.0);
        List<Entity> hits = w.getOtherEntities(p, box, e -> e instanceof LivingEntity && e.isAlive());
        for (Entity e : hits) {
            LivingEntity le = (LivingEntity) e;
            le.damage(w.getDamageSources().playerAttack(p), 16.0f);
            le.addVelocity(dir.x * 2.4, 0.75, dir.z * 2.4);
            le.velocityModified = true;
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 2));
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
        }
        w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 28, 1.2, 0.9, 1.2, 0.12);
        w.spawnParticles(ParticleTypes.ENCHANT, pos.x, pos.y, pos.z, 25, 1.0, 1.0, 1.0, 0.3);
        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.3f, 1.6f);
        st.charge = Math.min(100, st.charge + 35);
        p.sendMessage(Text.literal("COMMAND PULSE! (Cursor: " + st.charge + "%)"), true);
        return 18;
    }

    public static void tickAll(MinecraftServer srv) {
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            YellowState st = STATES.get(p.getUuid());
            if (st == null) continue;
            if (st.cooldown > 0) st.cooldown--;

            ServerWorld w = p.getServerWorld();

            // 3s Computer coding animation
            if (st.bootTicks > 0) {
                st.bootTicks--;
                if (st.bootTicks % 5 == 0) {
                    w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.1, p.getZ(), 10, 0.8, 0.8, 0.8, 0.08);
                    w.spawnParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 1.3, p.getZ(), 10, 0.6, 0.6, 0.6, 0.25);
                }
                if (st.bootTicks == 0) {
                    st.cursorTicks = 400; // 20 seconds
                    Powers.syncPlayer(p);
                    // Give Alan Becker Cursor item if not already owned
                    if (!p.getInventory().contains(new ItemStack(SparkPowers.ALAN_CURSOR))) {
                        p.giveItemStack(new ItemStack(SparkPowers.ALAN_CURSOR));
                        if (!p.getInventory().contains(new ItemStack(SparkPowers.COMMAND_STAFF))) p.giveItemStack(new ItemStack(SparkPowers.COMMAND_STAFF));
                    }
                    p.getAbilities().allowFlying = true;
                    p.sendAbilitiesUpdate();
                    w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), 40, 1.0, 1.0, 1.0, 0.12);
                    w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.2f, 1.4f);
                    p.sendMessage(Text.literal("ALAN CURSOR ACTIVATED (20s)!"), true);
                }
            }

            // Active Cursor Mode
            if (st.cursorTicks > 0) {
                st.cursorTicks--;
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 1, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 1, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 40, 0, false, false));
                if (!p.getAbilities().allowFlying) {
                    p.getAbilities().allowFlying = true;
                    p.sendAbilitiesUpdate();
                }
                if (p.age % 6 == 0) {
                    w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.5, p.getZ(), 3, 0.4, 0.3, 0.4, 0.02);
                }
                if (st.cursorTicks == 0) {
                    st.cooldown = 300; // 15s cooldown
                    if (!p.isCreative() && !p.isSpectator()) {
                        p.getAbilities().allowFlying = false;
                        p.getAbilities().flying = false;
                        p.sendAbilitiesUpdate();
                    }
                    Powers.syncPlayer(p);
                    p.sendMessage(Text.literal("Cursor Mode ended. Cooldown: 15s"), true);
                }
            }
        }
    }
}
