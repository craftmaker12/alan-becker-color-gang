package com.example.sparkpowers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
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

public class RedAbilities {
    public static class RedState {
        public boolean herobrine = false;
        public int charge = 0;
        public int cooldown = 0;
        public int animTicks = 0;
    }

    private static final Map<UUID, RedState> STATES = new HashMap<>();

    // Blockbench CustomModel (1).java hexadecagon head (Yarn 1.20.1)
    public static ModelPart createRedHeadPart() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        ModelPartData h = root.addChild("hexadecagon",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-1.0F, -25.9946F, -5.0F, 2.0F, 1.9891F, 10.0F, Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -30.0F, -0.9946F, 2.0F, 10.0F, 1.9891F, Dilation.NONE),
            ModelTransform.of(0.0F, 22.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        h.addChild("hexadecagon_r1",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-1.0F, -5.0F, -0.9946F, 2.0F, 10.0F, 1.9891F, Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -0.9946F, -5.0F, 2.0F, 1.9891F, 10.0F, Dilation.NONE),
            ModelTransform.of(0.0F, -25.0F, 0.0F, -0.3927F, 0.0F, 0.0F));
        h.addChild("hexadecagon_r2",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-1.0F, -5.0F, -0.9946F, 2.0F, 10.0F, 1.9891F, Dilation.NONE)
                .uv(0, 0).cuboid(-1.0F, -0.9946F, -5.0F, 2.0F, 1.9891F, 10.0F, Dilation.NONE),
            ModelTransform.of(0.0F, -25.0F, 0.0F, 0.3927F, 0.0F, 0.0F));
        h.addChild("hexadecagon_r3",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-1.0F, -0.9946F, -5.0F, 2.0F, 1.9891F, 10.0F, Dilation.NONE),
            ModelTransform.of(0.0F, -25.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
        h.addChild("hexadecagon_r4",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-1.0F, -0.9946F, -5.0F, 2.0F, 1.9891F, 10.0F, Dilation.NONE),
            ModelTransform.of(0.0F, -25.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        return TexturedModelData.of(md, 16, 16).createModel().getChild("hexadecagon");
    }

    public static ModelPart createHerobrineEyesPart() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("eyes",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-3.0F, -2.5F, -1.6F, 2.0F, 1.0F, 0.5F, Dilation.NONE)
                .uv(0, 0).cuboid(1.0F, -2.5F, -1.6F, 2.0F, 1.0F, 0.5F, Dilation.NONE),
            ModelTransform.pivot(0.0F, -2.0F, 0.0F));
        return TexturedModelData.of(md, 16, 16).createModel().getChild("eyes");
    }

    public static RedState get(ServerPlayerEntity p) {
        return STATES.computeIfAbsent(p.getUuid(), id -> new RedState());
    }

    public static boolean isHerobrine(UUID id) {
        RedState st = STATES.get(id);
        return st != null && st.herobrine;
    }

    public static void clear() {
        STATES.clear();
    }

    public static int use(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        RedState st = get(p);

        // Trigger Herobrine form when looking up (or full charge)
        if (!st.herobrine && (p.getPitch() < -55f || st.charge >= 100)) {
            if (st.cooldown > 0) {
                p.sendMessage(Text.literal("Herobrine Cooldown: " + (st.cooldown / 20) + "s"), true);
                return 8;
            }
            activateHerobrine(p, w, st);
            return 14;
        }

        // === HEROBRINE MODE ABILITIES (SUPER BUFFED) ===
        if (st.herobrine) {
            Vec3d dir = p.getRotationVector().normalize();
            if (p.isSneaking()) {
                // Teleport Slam
                Vec3d dest = p.getPos().add(dir.multiply(10.0));
                p.teleport(w, dest.x, Math.max(dest.y, p.getY()), dest.z, p.getYaw(), p.getPitch());
                Box box = new Box(dest.x - 5.5, dest.y - 3.0, dest.z - 5.5, dest.x + 5.5, dest.y + 4.0, dest.z + 5.5);
                for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                    LivingEntity le = (LivingEntity) e;
                    le.damage(w.getDamageSources().playerAttack(p), 20.0f);
                    Vec3d push = le.getPos().subtract(dest).normalize();
                    le.addVelocity(push.x * 2.5, 1.4, push.z * 2.5);
                    le.velocityModified = true;
                    le.setOnFireFor(5);
                }
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(dest.x, dest.y, dest.z);
                    bolt.setCosmetic(true);
                    w.spawnEntity(bolt);
                }
                w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, dest.x, dest.y + 0.5, dest.z, 2, 0.5, 0.5, 0.5, 0.0);
                w.spawnParticles(ParticleTypes.END_ROD, dest.x, dest.y + 1.0, dest.z, 45, 2.0, 1.0, 2.0, 0.15);
                w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.2f, 0.7f);
                p.sendMessage(Text.literal("HEROBRINE TELEPORT SLAM!"), true);
                return 22;
            }

            // Triple Lightning Barrage
            Vec3d base = p.getEyePos().add(dir.multiply(10.0));
            for (int i = -1; i <= 1; i++) {
                Vec3d offset = new Vec3d(-dir.z * i * 2.2, 0, dir.x * i * 2.2);
                Vec3d t = base.add(offset);
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(t.x, t.y, t.z);
                    w.spawnEntity(bolt);
                }
                w.spawnParticles(ParticleTypes.END_ROD, t.x, t.y + 1.0, t.z, 20, 0.7, 1.2, 0.7, 0.12);
            }
            Box box = new Box(base.x - 5.0, base.y - 3.5, base.z - 5.0, base.x + 5.0, base.y + 4.5, base.z + 5.0);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 24.0f);
                le.addVelocity(dir.x * 2.2, 1.1, dir.z * 2.2);
                le.velocityModified = true;
                le.setOnFireFor(6);
            }
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.HOSTILE, 0.9f, 0.65f);
            p.sendMessage(Text.literal("HEROBRINE TRIPLE STRIKE!"), true);
            return 18;
        }

        // === NORMAL RED (SUPER BUFFED & FUN) ===
        if (p.isSneaking()) {
            // Cake Prank (huge blast, no block griefing)
            Vec3d pos = p.getEyePos().add(p.getRotationVector().multiply(4.5));
            Box box = new Box(pos.x - 5.0, pos.y - 3.5, pos.z - 5.0, pos.x + 5.0, pos.y + 3.5, pos.z + 5.0);
            List<Entity> hits = w.getOtherEntities(p, box, e -> e instanceof LivingEntity && e.isAlive());
            for (Entity e : hits) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().playerAttack(p), 18.0f);
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3));
                le.addVelocity(0, 1.65, 0);
                le.velocityModified = true;
            }
            w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y, pos.z, 1, 0.2, 0.2, 0.2, 0.0);
            w.spawnParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 35, 1.5, 0.8, 1.5, 0.12);
            w.spawnParticles(ParticleTypes.HEART, pos.x, pos.y + 0.5, pos.z, 12, 1.2, 0.8, 1.2, 0.05);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.2f, 1.3f);
            st.charge = Math.min(100, st.charge + 40);
            p.sendMessage(Text.literal("MEGA CAKE PRANK! (Herobrine: " + st.charge + "%)"), true);
            return 24;
        }

        // Punch Prank (high-speed dash + massive knockback)
        Vec3d dir = p.getRotationVector().normalize();
        p.addVelocity(dir.x * 1.5, 0.35, dir.z * 1.5);
        p.velocityModified = true;
        Vec3d hitCenter = p.getEyePos().add(dir.multiply(3.2));
        Box box = new Box(hitCenter.x - 3.0, hitCenter.y - 2.2, hitCenter.z - 3.0, hitCenter.x + 3.0, hitCenter.y + 2.2, hitCenter.z + 3.0);
        List<Entity> hits = w.getOtherEntities(p, box, e -> e instanceof LivingEntity && e.isAlive());
        for (Entity e : hits) {
            LivingEntity le = (LivingEntity) e;
            le.damage(w.getDamageSources().playerAttack(p), 16.0f);
            le.addVelocity(dir.x * 3.0, 0.9, dir.z * 3.0);
            le.velocityModified = true;
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2));
        }
        w.spawnParticles(ParticleTypes.CRIT, hitCenter.x, hitCenter.y, hitCenter.z, 30, 0.7, 0.7, 0.7, 0.25);
        w.spawnParticles(ParticleTypes.SWEEP_ATTACK, hitCenter.x, hitCenter.y, hitCenter.z, 3, 0.5, 0.5, 0.5, 0.0);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.PLAYERS, 1.3f, 1.0f);
        st.charge = Math.min(100, st.charge + 25);
        p.sendMessage(Text.literal("MEGA PUNCH PRANK! (Herobrine: " + st.charge + "%)"), true);
        return 14;
    }

    private static void activateHerobrine(ServerPlayerEntity p, ServerWorld w, RedState st) {
        st.herobrine = true;
        st.charge = 0;
        st.animTicks = 40;
        LightningEntity cosmetic = EntityType.LIGHTNING_BOLT.create(w);
        if (cosmetic != null) {
            cosmetic.refreshPositionAfterTeleport(p.getX(), p.getY(), p.getZ());
            cosmetic.setCosmetic(true);
            w.spawnEntity(cosmetic);
        }
        w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 50, 0.8, 1.2, 0.8, 0.06);
        w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), 45, 0.9, 1.2, 0.9, 0.14);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.0f, 0.8f);
        p.getAbilities().allowFlying = true;
        p.sendAbilitiesUpdate();
        Powers.syncPlayer(p);
        p.sendMessage(Text.literal("HEROBRINE POSSESSED RED!"), true);
    }

    public static boolean allowDamage(LivingEntity ent, DamageSource src, float amt) {
        if (!(ent instanceof ServerPlayerEntity p)) return true;
        RedState st = STATES.get(p.getUuid());
        if (st == null || !st.herobrine) return true;

        if (amt >= p.getHealth()) {
            ServerWorld w = p.getServerWorld();
            st.herobrine = false;
            st.cooldown = 300; // 15s cooldown
            st.animTicks = 0;
            p.setHealth(p.getMaxHealth());
            p.clearStatusEffects();
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 3));
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().allowFlying = false;
                p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
            }
            // Knock back nearby attackers
            Box box = p.getBoundingBox().expand(6.0);
            for (Entity e : w.getOtherEntities(p, box, en -> en instanceof LivingEntity && en.isAlive())) {
                Vec3d push = e.getPos().subtract(p.getPos()).normalize();
                e.addVelocity(push.x * 2.5, 1.0, push.z * 2.5);
                e.velocityModified = true;
            }
            w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 60, 1.0, 1.2, 1.0, 0.1);
            w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 40, 1.0, 1.2, 1.0, 0.15);
            w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.PLAYERS, 1.0f, 1.2f);
            Powers.syncPlayer(p);
            p.sendMessage(Text.literal("Herobrine left your body! Back to Red."), true);
            return false;
        }
        return true;
    }

    public static void tickAll(MinecraftServer srv) {
        // BOOST_LEGACY: Strong & fast combat buffs for Victim, TDL, and TCO too
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            PowerType t = Powers.getType(p);
                        if (t == PowerType.KING && !p.getInventory().contains(new net.minecraft.item.ItemStack(SparkPowers.ICON_STAFF))) {
                p.giveItemStack(new net.minecraft.item.ItemStack(SparkPowers.ICON_STAFF));
            }
            if (t == PowerType.GREEN && !p.getInventory().contains(new net.minecraft.item.ItemStack(SparkPowers.NOTE_STAFF))) {
                p.giveItemStack(new net.minecraft.item.ItemStack(SparkPowers.NOTE_STAFF));
            }
            if (t == PowerType.UMBREX || t == PowerType.PYRRA || t == PowerType.VICTIM) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 1, false, false));
            }
        }

        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            RedState st = STATES.get(p.getUuid());
            if (st == null) continue;
            if (st.cooldown > 0) st.cooldown--;
            if (st.herobrine) {
                ServerWorld w = p.getServerWorld();
                if (st.animTicks > 0) {
                    st.animTicks--;
                    w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.1, p.getZ(), 8, 0.6, 0.9, 0.6, 0.05);
                    w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.8, p.getZ(), 5, 0.5, 0.7, 0.5, 0.03);
                } else if (p.age % 6 == 0) {
                    w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.6, p.getZ(), 2, 0.25, 0.25, 0.25, 0.01);
                }
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 3, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 2, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 40, 0, false, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 1, false, false));
                if (!p.getAbilities().allowFlying) {
                    p.getAbilities().allowFlying = true;
                    p.sendAbilitiesUpdate();
                }
            }
        }
    }
}
