package com.example.sparkpowers.entity;

import com.example.sparkpowers.SparkPowers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BallistaBossEntity extends HostileEntity {
    private final ServerBossBar bossBar = new ServerBossBar(
        Text.literal("BALLISTA [MERCENARY BOSS]"),
        BossBar.Color.RED,
        BossBar.Style.NOTCHED_10
    );
    private int attackCd = 40;
    private int slamCd = 110;
    private boolean phase2 = false;

    public BallistaBossEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 150;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 400.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
            .add(EntityAttributes.GENERIC_ARMOR, 10.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());

        if (!(this.getWorld() instanceof ServerWorld w)) return;
        LivingEntity target = this.getTarget();

        // Phase 2 Rage trigger at 50% HP
        if (!this.phase2 && this.getHealth() <= this.getMaxHealth() * 0.5f) {
            this.phase2 = true;
            this.bossBar.setName(Text.literal("BALLISTA [RAGE PHASE 2]"));
            this.bossBar.setColor(BossBar.Color.PURPLE);
            w.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.4f, 0.8f);
            w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.5, 0.5, 0.5, 0.0);
            // Summon 2 ViraBot Spider minions
            for (int i = -1; i <= 1; i += 2) {
                GlitchSpiderEntity sp = SparkPowers.GLITCH_SPIDER.create(w);
                if (sp != null) {
                    sp.refreshPositionAndAngles(this.getX() + i * 2.5, this.getY(), this.getZ(), 0, 0);
                    w.spawnEntity(sp);
                }
            }
        }

        if (target == null || !target.isAlive()) return;
        double dist = this.distanceTo(target);

        // Ranged fireball / lightning barrage
        if (this.attackCd-- <= 0 && dist < 32.0) {
            this.attackCd = this.phase2 ? 32 : 55;
            Vec3d d = target.getEyePos().subtract(this.getEyePos()).normalize();
            SmallFireballEntity fb = new SmallFireballEntity(w, this, d.x, d.y, d.z);
            fb.setPosition(this.getX(), this.getEyeY(), this.getZ());
            w.spawnEntity(fb);
            if (this.phase2) {
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
                    w.spawnEntity(bolt);
                }
            }
            w.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1.0f, 0.9f);
        }

        // Jump Slam AoE shockwave
        if (this.slamCd-- <= 0 && dist < 18.0) {
            this.slamCd = this.phase2 ? 75 : 120;
            Vec3d dash = target.getPos().subtract(this.getPos()).normalize();
            this.addVelocity(dash.x * 1.4, 0.85, dash.z * 1.4);
            this.velocityModified = true;
            Box box = new Box(this.getX() - 4.5, this.getY() - 1.5, this.getZ() - 4.5, this.getX() + 4.5, this.getY() + 3.0, this.getZ() + 4.5);
            for (Entity e : w.getOtherEntities(this, box, en -> en instanceof LivingEntity && en.isAlive())) {
                LivingEntity le = (LivingEntity) e;
                le.damage(w.getDamageSources().mobAttack(this), this.phase2 ? 16.0f : 11.0f);
                Vec3d push = le.getPos().subtract(this.getPos()).normalize();
                le.addVelocity(push.x * 2.0, 0.85, push.z * 2.0);
                le.velocityModified = true;
            }
            w.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 6, 1.0, 0.4, 1.0, 0.05);
            w.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.1f, 0.8f);
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld w) {
            this.dropItem(Items.NETHER_STAR);
            w.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0, this.getZ(), 50, 1.5, 1.5, 1.5, 0.15);
            if (source.getAttacker() instanceof ServerPlayerEntity p) {
                p.sendMessage(Text.literal("BALLISTA DEFEATED!"), true);
            }
        }
    }
}
