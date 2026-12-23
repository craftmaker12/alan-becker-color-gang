/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.effect.StatusEffectInstance
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityType
 *  net.minecraft.entity.mob.MobEntity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.mob.PathAwareEntity
 *  net.minecraft.entity.ai.goal.SwimGoal
 *  net.minecraft.entity.ai.goal.Goal
 *  net.minecraft.entity.ai.goal.PounceAtTargetGoal
 *  net.minecraft.entity.ai.goal.LookAtEntityGoal
 *  net.minecraft.entity.ai.goal.MeleeAttackGoal
 *  net.minecraft.entity.ai.goal.WanderAroundFarGoal
 *  net.minecraft.entity.ai.goal.RevengeGoal
 *  net.minecraft.entity.ai.goal.ActiveTargetGoal
 *  net.minecraft.entity.mob.HostileEntity
 *  net.minecraft.entity.mob.SpiderEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.world.World
 *  net.minecraft.entity.attribute.DefaultAttributeContainer$Builder
 *  net.minecraft.entity.attribute.EntityAttributes
 */
package com.example.sparkpowers.entity;

import java.util.UUID;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;

public class GlitchSpiderEntity
extends SpiderEntity {
    private UUID owner;

    public GlitchSpiderEntity(EntityType<? extends SpiderEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return SpiderEntity.createSpiderAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.45).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    protected void initGoals() {
        this.goalSelector.add(1, (Goal)new SwimGoal((MobEntity)this));
        this.goalSelector.add(3, (Goal)new PounceAtTargetGoal((MobEntity)this, 0.4f));
        this.goalSelector.add(4, (Goal)new MeleeAttackGoal((PathAwareEntity)this, 1.0, true));
        this.goalSelector.add(5, (Goal)new WanderAroundFarGoal((PathAwareEntity)this, 0.8));
        this.goalSelector.add(6, (Goal)new LookAtEntityGoal((MobEntity)this, PlayerEntity.class, 8.0f));
        this.targetSelector.add(1, (Goal)new RevengeGoal((PathAwareEntity)this, new Class[0]));
        this.targetSelector.add(2, (Goal)new ActiveTargetGoal((MobEntity)this, HostileEntity.class, 10, true, false, e -> !(e instanceof GlitchSpiderEntity)));
    }

    public boolean canTarget(LivingEntity target) {
        if (target instanceof GlitchSpiderEntity || target.getUuid().equals(this.owner)) {
            return false;
        }
        return super.canTarget(target);
    }

    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)target;
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 1), (Entity)this);
        }
        return hit;
    }

    public void tick() {
        LivingEntity victim;
        super.tick();
        if (this.getWorld().isClient) {
            return;
        }
        if (this.owner == null || this.age > 1200) {
            this.discard();
            return;
        }
        PlayerEntity player = this.getWorld().getPlayerByUuid(this.owner);
        if (player != null && this.age % 10 == 0 && (victim = player.getAttacking()) != null && victim.isAlive() && this.canTarget(victim)) {
            this.setTarget(victim);
        }
    }

    public boolean shouldSave() {
        return false;
    }
}

