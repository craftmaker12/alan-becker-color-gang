/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.networking.v1.PacketByteBufs
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
 *  net.minecraft.entity.damage.DamageSource
 *  net.minecraft.entity.effect.StatusEffectInstance
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityType
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.LightningEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.projectile.FireballEntity
 *  net.minecraft.entity.projectile.ProjectileUtil
 *  net.minecraft.world.World
 *  net.minecraft.world.World$ExplosionSourceType
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.particle.DustParticleEffect
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.particle.ParticleTypes
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.network.PacketByteBuf
 *  net.minecraft.text.Text
 *  net.minecraft.util.Identifier
 *  net.minecraft.server.world.ServerWorld
 *  net.minecraft.server.network.ServerPlayerEntity
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.registry.tag.DamageTypeTags
 *  net.minecraft.server.MinecraftServer
 *  org.joml.Vector3f
 */
package com.example.sparkpowers;

import com.example.sparkpowers.PowerSaveState;
import com.example.sparkpowers.PowerType;
import com.example.sparkpowers.SparkPowers;
import com.example.sparkpowers.entity.GlitchSpiderEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import org.joml.Vector3f;

public final class Powers {
    public static final Identifier SYNC = SparkPowers.id("sync");
    private static final int AWAKEN_TICKS = 900;
    private static final int MAX_SPIDERS = 12;
    private static final DustParticleEffect GREEN = new DustParticleEffect(new Vector3f(0.15f, 1.0f, 0.25f), 2.2f);
    private static final DustParticleEffect FIRE = new DustParticleEffect(new Vector3f(1.0f, 0.4f, 0.0f), 2.0f);
    private static final DustParticleEffect VIRUS = new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 2.3f);
    private static final DustParticleEffect HACK = new DustParticleEffect(new Vector3f(0.85f, 0.85f, 0.9f), 1.6f);
    private static final Map<UUID, State> STATES = new HashMap<UUID, State>();
    private static final Map<UUID, List<GlitchSpiderEntity>> SPIDERS = new HashMap<UUID, List<GlitchSpiderEntity>>();
    private static final List<Bolt> BOLTS = new ArrayList<Bolt>();

    private Powers() {
    }

    private static State state(ServerPlayerEntity p) {
        return STATES.computeIfAbsent(p.getUuid(), id -> new State());
    }

    public static void clear() {
        STATES.clear();
        SPIDERS.clear();
        BOLTS.clear();
    }

    public static void cycle(ServerPlayerEntity p) {
        State s = Powers.state(p);
        s.type = s.type.next();
        s.awakenTicks = 0;
        s.rage = 0.0f;
        Powers.removeSpiders(p);
        Powers.applyFlight(p, s);
        Powers.sync(p);
        PowerSaveState save = PowerSaveState.get(p.getServer());
        save.saved.put(p.getUuid(), s.type);
        save.markDirty();
        p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ILLUSIONER_PREPARE_MIRROR, SoundCategory.PLAYERS, 1.0f, 1.2f);
        p.sendMessage((Text)Text.literal((String)("Character: " + s.type.getTitle())), true);
    }

    public static int useAbility(ServerPlayerEntity p) {
        State s = Powers.state(p);
        boolean sn = p.isSneaking();
        return switch (s.type) {
            case BLUE -> {
                yield BlueAbilities.use(p);
            }
            case GREEN -> {
                yield GreenAbilities.use(p);
            }
            case YELLOW -> {
                yield YellowAbilities.use(p);
            }
            case RED -> {
                yield RedAbilities.use(p);
            }
            case VOLTIX -> {
                if ((s.awakenTicks > 0 || (RedAbilities.isHerobrine(p.getUuid()) || YellowAbilities.isCursorActive(p.getUuid())))) {
                    if (sn) {
                        yield Powers.shock(p, GREEN, 42.0f, 22);
                    }
                    yield Powers.laser(p, GREEN, 38.0f, 4.5f, false, 10);
                }
                if (sn) {
                    yield Powers.awaken(p, s);
                }
                yield Powers.charge(p, s);
            }
            case PYRRA -> {
                if (sn) {
                    yield Powers.laser(p, FIRE, 30.0f, 3.5f, true, 12);
                }
                yield Powers.fireballs(p);
            }
            case UMBREX -> {
                if (sn) {
                    yield Powers.spiders(p);
                }
                yield Powers.bolts(p);
            }
            case VICTIM -> {
                if (sn) {
                    yield Powers.shock(p, HACK, 18.0f, 18);
                }
                yield Powers.trap(p);
            }
            case AGENT -> {
                if (sn) {
                    yield Powers.grab(p);
                }
                yield Powers.pause(p);
            }
            case KING -> {
                if (sn) {
                    yield Powers.vortex(p);
                }
                yield Powers.laser(p, new DustParticleEffect(new Vector3f(0.55f, 0.1f, 0.95f), 2.3f), 35.0f, 4.0f, false, 12);
            }
            default -> {
                p.sendMessage((Text)Text.literal((String)"Use Selector first!"), true);
                yield 10;
            }
        };
    }

    private static int awaken(ServerPlayerEntity p, State s) {
        s.rage = 100.0f;
        s.awakenTicks = 900;
        Powers.applyFlight(p, s);
        Powers.sync(p);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 4));
        p.getWorld().playSound(null, p.getBlockPos(), SparkPowers.AWAKENED_SOUND, SoundCategory.PLAYERS, 1.0f, 1.0f);
        p.sendMessage((Text)Text.literal((String)"AWAKENED OVERDRIVE!"), true);
        return 12;
    }

    private static int charge(ServerPlayerEntity p, State s) {
        s.rage = Math.min(100.0f, s.rage + 50.0f);
        p.sendMessage((Text)Text.literal((String)("Angry: " + (int)s.rage + "% [Sneak+SEC]")), true);
        return 6;
    }

    private static int laser(ServerPlayerEntity p, DustParticleEffect c, float dmg, float bl, boolean burn, int cd) {
        LightningEntity bolt;
        Vec3d d;
        Vec3d end;
        Vec3d st;
        ServerWorld w = p.getServerWorld();
        BlockHitResult b = w.raycast(new RaycastContext(st = p.getEyePos(), end = st.add((d = p.getRotationVec(1.0f)).multiply(75.0)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)p));
        if (b.getType() != HitResult.Type.MISS) {
            end = b.getPos();
        }
        for (Entity e : w.getOtherEntities((Entity)p, new Box(st, end).expand(2.2), ent -> ent instanceof LivingEntity && ent.isAlive())) {
            e.damage(p.getDamageSources().indirectMagic((Entity)p, (Entity)p), dmg);
            if (!burn) continue;
            e.setOnFireFor(12);
        }
        w.createExplosion((Entity)p, end.x, end.y, end.z, bl, World.ExplosionSourceType.NONE);
        if (burn && (bolt = (LightningEntity)EntityType.LIGHTNING_BOLT.create((World)w)) != null) {
            bolt.refreshPositionAfterTeleport(end);
            w.spawnEntity((Entity)bolt);
        }
        for (double i = 1.0; i < st.distanceTo(end); i += 0.35) {
            Vec3d pt = st.add(d.multiply(i));
            w.spawnParticles((ParticleEffect)c, pt.x, pt.y - 0.1, pt.z, 4, 0.1, 0.1, 0.1, 0.0);
        }
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.PLAYERS, 1.0f, 1.4f);
        return cd;
    }

    private static int shock(ServerPlayerEntity p, DustParticleEffect c, float dmg, int cd) {
        ServerWorld w = p.getServerWorld();
        Vec3d pos = p.getPos();
        w.createExplosion((Entity)p, pos.x, pos.y + 1.0, pos.z, 5.0f, World.ExplosionSourceType.NONE);
        for (Entity e : w.getOtherEntities((Entity)p, p.getBoundingBox().expand(16.0), ent -> ent instanceof LivingEntity)) {
            e.damage(p.getDamageSources().indirectMagic((Entity)p, (Entity)p), dmg);
            if (e instanceof LivingEntity) {
                LivingEntity le = (LivingEntity)e;
                le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 160, 3));
            }
            Vec3d push = e.getPos().subtract(pos).normalize().multiply(3.2);
            e.addVelocity(push.x, 1.4, push.z);
        }
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 4));
        w.spawnParticles((ParticleEffect)c, pos.x, pos.y + 1.0, pos.z, 120, 4.0, 2.0, 4.0, 0.15);
        w.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0f, 1.1f);
        return cd;
    }

    private static int trap(ServerPlayerEntity p) {
        Entity class_12972;
        Vec3d d;
        Vec3d end;
        ServerWorld w = p.getServerWorld();
        Vec3d st = p.getEyePos();
        EntityHitResult hit = ProjectileUtil.raycast((Entity)p, (Vec3d)st, (Vec3d)(end = st.add((d = p.getRotationVec(1.0f)).multiply(35.0))), (Box)new Box(st, end).expand(1.5), e -> e instanceof LivingEntity && e.isAlive(), (double)st.squaredDistanceTo(end));
        if (hit != null && (class_12972 = hit.getEntity()) instanceof LivingEntity) {
            LivingEntity t = (LivingEntity)class_12972;
            t.damage(p.getDamageSources().indirectMagic((Entity)p, (Entity)p), 12.0f);
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 4));
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0));
            w.spawnParticles((ParticleEffect)HACK, t.getX(), t.getY() + 1.0, t.getZ(), 40, 0.6, 0.8, 0.6, 0.0);
        }
        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.8f);
        return 12;
    }

    private static int vortex(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        Vec3d c = p.getEyePos().add(p.getRotationVec(1.0f).multiply(8.0));
        for (Entity e : w.getOtherEntities((Entity)p, new Box(c, c).expand(14.0), ent -> ent instanceof LivingEntity)) {
            Vec3d pull = c.subtract(e.getPos()).normalize().multiply(2.0);
            e.setVelocity(pull);
            e.damage(p.getDamageSources().indirectMagic((Entity)p, (Entity)p), 25.0f);
        }
        w.createExplosion((Entity)p, c.x, c.y, c.z, 4.0f, World.ExplosionSourceType.NONE);
        w.spawnParticles((ParticleEffect)new DustParticleEffect(new Vector3f(0.55f, 0.1f, 0.95f), 2.3f), c.x, c.y, c.z, 100, 3.0, 3.0, 3.0, 0.1);
        return 18;
    }

    private static int pause(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        for (Entity e : w.getOtherEntities((Entity)p, p.getBoundingBox().expand(14.0), ent -> ent instanceof LivingEntity)) {
            if (!(e instanceof LivingEntity)) continue;
            LivingEntity le = (LivingEntity)e;
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 250));
            le.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 100, 250));
            le.setVelocity(Vec3d.ZERO);
        }
        w.spawnParticles((ParticleEffect)ParticleTypes.ENCHANT, p.getX(), p.getY() + 1.0, p.getZ(), 60, 4.0, 1.0, 4.0, 0.1);
        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.0f, 0.7f);
        p.sendMessage((Text)Text.literal((String)"PAUSED (5s)!"), true);
        return 22;
    }

    private static int grab(ServerPlayerEntity p) {
        Vec3d d;
        Vec3d end;
        ServerWorld w = p.getServerWorld();
        Vec3d st = p.getEyePos();
        EntityHitResult hit = ProjectileUtil.raycast((Entity)p, (Vec3d)st, (Vec3d)(end = st.add((d = p.getRotationVec(1.0f)).multiply(28.0))), (Box)new Box(st, end).expand(1.5), e -> e instanceof LivingEntity && e.isAlive(), (double)st.squaredDistanceTo(end));
        if (hit != null) {
            Entity t = hit.getEntity();
            t.damage(p.getDamageSources().playerAttack((PlayerEntity)p), 14.0f);
            t.addVelocity(d.x * 3.0, 1.4, d.z * 3.0);
            w.playSound(null, p.getBlockPos(), (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 1.0f, 1.4f);
        }
        return 10;
    }

    private static int fireballs(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        Vec3d d = p.getRotationVec(1.0f);
        for (int i = -2; i <= 2; ++i) {
            Vec3d o = d.rotateY((float)i * 0.1f);
            FireballEntity b = new FireballEntity((World)w, (LivingEntity)p, o.x, o.y, o.z, 4);
            b.setPosition(p.getX() + o.x * 1.5, p.getEyeY() - 0.2 + o.y * 1.5, p.getZ() + o.z * 1.5);
            w.spawnEntity((Entity)b);
        }
        w.playSound(null, p.getBlockPos(), SparkPowers.FIRE_SOUND, SoundCategory.PLAYERS, 1.0f, 1.0f);
        return 12;
    }

    private static int bolts(ServerPlayerEntity p) {
        Vec3d d = p.getRotationVec(1.0f);
        for (int i = -2; i <= 2; ++i) {
            Bolt b = new Bolt();
            b.owner = p;
            b.world = p.getServerWorld();
            Vec3d sp = d.rotateY((float)i * 0.08f);
            b.pos = p.getEyePos().add(sp);
            b.velocity = sp.multiply(2.4);
            BOLTS.add(b);
        }
        p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.0f, 0.7f);
        return 8;
    }

    private static void tickBolts() {
        Iterator<Bolt> it = BOLTS.iterator();
        while (it.hasNext()) {
            EntityHitResult hit;
            Bolt b = it.next();
            Vec3d nx = b.pos.add(b.velocity);
            BlockHitResult bl = b.world.raycast(new RaycastContext(b.pos, nx, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)b.owner));
            if (bl.getType() != HitResult.Type.MISS) {
                nx = bl.getPos();
            }
            if ((hit = ProjectileUtil.raycast((Entity)b.owner, (Vec3d)b.pos, (Vec3d)nx, (Box)new Box(b.pos, nx).expand(1.2), e -> e instanceof LivingEntity && e.isAlive(), (double)(b.pos.squaredDistanceTo(nx) + 1.0))) != null) {
                nx = hit.getPos();
                hit.getEntity().damage(b.owner.getDamageSources().indirectMagic((Entity)b.owner, (Entity)b.owner), 22.0f);
            }
            b.pos = nx;
            b.world.spawnParticles((ParticleEffect)VIRUS, nx.x, nx.y, nx.z, 15, 0.2, 0.2, 0.2, 0.0);
            if (hit != null || bl.getType() != HitResult.Type.MISS) {
                b.world.createExplosion((Entity)b.owner, nx.x, nx.y, nx.z, 4.5f, World.ExplosionSourceType.NONE);
                it.remove();
                continue;
            }
            if (--b.life > 0) continue;
            it.remove();
        }
    }

    private static int spiders(ServerPlayerEntity p) {
        List l = SPIDERS.computeIfAbsent(p.getUuid(), id -> new ArrayList());
        l.removeIf(s -> !((net.minecraft.entity.Entity)s).isAlive());
        for (int i = 0; i < 5 && l.size() < 12; ++i) {
            GlitchSpiderEntity sp = (GlitchSpiderEntity)SparkPowers.GLITCH_SPIDER.create((World)p.getServerWorld());
            if (sp == null) continue;
            sp.refreshPositionAndAngles(p.getX() + (double)(i - 2), p.getY(), p.getZ() + 1.0, p.getYaw(), 0.0f);
            sp.setOwner(p.getUuid());
            p.getServerWorld().spawnEntity((Entity)sp);
            l.add(sp);
        }
        p.getServerWorld().createExplosion((Entity)p, p.getX(), p.getY(), p.getZ(), 2.5f, World.ExplosionSourceType.NONE);
        p.getServerWorld().spawnParticles((ParticleEffect)VIRUS, p.getX(), p.getY() + 1.0, p.getZ(), 60, 2.0, 0.8, 2.0, 0.0);
        p.sendMessage((Text)Text.literal((String)("ViraBot Army: " + l.size() + "/12")), true);
        return 15;
    }

    private static void removeSpiders(ServerPlayerEntity p) {
        List<GlitchSpiderEntity> l = SPIDERS.remove(p.getUuid());
        if (l != null) {
            l.forEach(Entity::discard);
        }
    }

    public static boolean allowDamage(LivingEntity ent, DamageSource src, float amt) {
        if (!RedAbilities.allowDamage(ent, src, amt)) return false;
        ServerPlayerEntity p;
        block9: {
            block8: {
                if (!(ent instanceof ServerPlayerEntity)) break block8;
                p = (ServerPlayerEntity)ent;
                if (!src.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) break block9;
            }
            return true;
        }
        State s = Powers.state(p);
        if ((s.type == PowerType.PYRRA || s.type == PowerType.UMBREX) && (src.isIn(DamageTypeTags.IS_FIRE) || src.isIn(DamageTypeTags.IS_EXPLOSION))) {
            return false;
        }
        if (s.type != PowerType.VOLTIX) {
            return true;
        }
        if ((s.awakenTicks > 0 || (RedAbilities.isHerobrine(p.getUuid()) || YellowAbilities.isCursorActive(p.getUuid())))) {
            return false;
        }
        if (!p.isCreative() && p.timeUntilRegen <= 10) {
            s.rage = Math.min(100.0f, s.rage + amt * 9.0f);
            if (s.rage >= 100.0f) {
                Powers.awaken(p, s);
                return false;
            }
        }
        return true;
    }

    public static void syncPlayer(ServerPlayerEntity p) {
        sync(p);
    }

    public static PowerType getType(ServerPlayerEntity p) {
        return state(p).type;
    }

    public static void tick(MinecraftServer srv) {
        RedAbilities.tickAll(srv);
        YellowAbilities.tickAll(srv);
        BlueAbilities.tickAll(srv);
        GreenAbilities.tickAll(srv);
        Powers.tickBolts();
        for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
            boolean fl;
            State s = Powers.state(p);
            if (s.type == PowerType.NONE || !p.isAlive()) continue;
            ServerWorld w = p.getServerWorld();
            if (p.age % 20 == 0) {
                if (s.type == PowerType.VOLTIX) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 3, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 40, 2, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 2, false, false, true));
                }
                if (s.type == PowerType.PYRRA) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 2, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 2, false, false, true));
                }
                if (s.type == PowerType.KING) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 3, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 2, false, false, true));
                }
                if (s.type == PowerType.UMBREX) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 3, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 2, false, false, true));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, false, false, true));
                }
                if (s.type == PowerType.VICTIM || s.type == PowerType.KING || s.type == PowerType.AGENT) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 1, false, false, true));
                }
            }
            if (s.type == PowerType.VOLTIX) {
                if (s.awakenTicks > 0) {
                    --s.awakenTicks;
                    w.spawnParticles((ParticleEffect)GREEN, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.6, 0.9, 0.6, 0.0);
                    if (s.awakenTicks == 0) {
                        s.rage = 0.0f;
                        Powers.applyFlight(p, s);
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 200, 0));
                        Powers.sync(p);
                    }
                }
                if (p.age % 10 == 0) {
                    p.sendMessage((Text)Text.literal((String)(s.awakenTicks > 0 ? "AWAKENED OVERDRIVE " + (s.awakenTicks / 20 + 1) + "s" : "Angry: " + (int)s.rage + "% [Sneak+SEC]")), true);
                }
            }
            if (Powers.flies(s) && !p.getAbilities().allowFlying) {
                Powers.applyFlight(p, s);
            }
            if ((fl = p.getAbilities().flying) != s.flying) {
                s.flying = fl;
                Powers.sync(p);
            }
            if (s.type == PowerType.PYRRA && fl) {
                w.spawnParticles((ParticleEffect)ParticleTypes.FLAME, p.getX(), p.getY(), p.getZ(), 6, 0.25, 0.1, 0.25, 0.02);
            }
            if (s.type != PowerType.UMBREX || !fl) continue;
            w.spawnParticles((ParticleEffect)VIRUS, p.getX(), p.getY(), p.getZ(), 5, 0.25, 0.1, 0.25, 0.0);
        }
    }

    private static boolean flies(State s) {
        return s.type == PowerType.PYRRA || s.type == PowerType.UMBREX || s.type == PowerType.VICTIM || s.type == PowerType.KING || s.awakenTicks > 0;
    }

    private static void applyFlight(ServerPlayerEntity p, State s) {
        boolean c;
        p.getAbilities().allowFlying = c = Powers.flies(s) || p.isCreative() || p.isSpectator();
        if (!c) {
            p.getAbilities().flying = false;
        }
        p.sendAbilitiesUpdate();
    }

    public static void onJoin(ServerPlayerEntity j) {
        State s = Powers.state(j);
        PowerType sv = PowerSaveState.get((MinecraftServer)j.getServer()).saved.get(j.getUuid());
        if (sv != null) {
            s.type = sv;
        }
        Powers.applyFlight(j, s);
        for (ServerPlayerEntity o : j.getServer().getPlayerManager().getPlayerList()) {
            Powers.send(j, o, Powers.state(o));
        }
        Powers.sync(j);
    }

    public static void onRespawn(ServerPlayerEntity p) {
        State s = Powers.state(p);
        s.rage = 0.0f;
        s.awakenTicks = 0;
        s.flying = false;
        Powers.applyFlight(p, s);
        Powers.sync(p);
    }

    private static void sync(ServerPlayerEntity sub) {
        State s = Powers.state(sub);
        for (ServerPlayerEntity v : sub.getServer().getPlayerManager().getPlayerList()) {
            Powers.send(v, sub, s);
        }
    }

    private static void send(ServerPlayerEntity v, ServerPlayerEntity sub, State s) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(sub.getUuid());
        buf.writeEnumConstant((Enum)s.type);
        buf.writeBoolean(s.awakenTicks > 0 || RedAbilities.isHerobrine(v.getUuid()) || YellowAbilities.isCursorActive(v.getUuid()));
        buf.writeBoolean(s.flying);
        ServerPlayNetworking.send((ServerPlayerEntity)v, (Identifier)SYNC, (PacketByteBuf)buf);
    }

    private static final class State {
        PowerType type = PowerType.NONE;
        float rage;
        int awakenTicks;
        boolean flying;

        private State() {
        }
    }

    private static final class Bolt {
        ServerPlayerEntity owner;
        ServerWorld world;
        Vec3d pos;
        Vec3d velocity;
        int life = 60;

        private Bolt() {
        }
    }
}

