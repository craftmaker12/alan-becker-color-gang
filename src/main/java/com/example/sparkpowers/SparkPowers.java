/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
 *  net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
 *  net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
 *  net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
 *  net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder
 *  net.minecraft.entity.EntityType
 *  net.minecraft.entity.SpawnGroup
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$Settings
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.registry.Registry
 *  net.minecraft.util.Identifier
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.entity.EntityDimensions
 *  net.minecraft.entity.attribute.DefaultAttributeContainer$Builder
 *  net.minecraft.registry.RegistryKey
 *  net.minecraft.item.ItemGroups
 *  net.minecraft.registry.Registries
 */
package com.example.sparkpowers;

import com.example.sparkpowers.Powers;
import com.example.sparkpowers.entity.GlitchSpiderEntity;
import com.example.sparkpowers.item.AbilityItem;
import com.example.sparkpowers.item.AlanCursorItem;
import com.example.sparkpowers.item.SelectorItem;
import com.example.sparkpowers.item.ViraBladeItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.registry.RegistryKey;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;

public class SparkPowers
implements ModInitializer {
    public static final String MOD_ID = "sparkpowers";
    public static Item SELECTOR;
    public static Item ABILITY;
    public static Item VIRA_BLADE;
    public static Item COMMAND_STAFF;
    public static Item ICON_STAFF;
    public static Item NOTE_STAFF;
    public static Item ALAN_CURSOR;
    public static SoundEvent AWAKENED_SOUND;
    public static SoundEvent FIRE_SOUND;
    public static EntityType<GlitchSpiderEntity> GLITCH_SPIDER;
    public static EntityType<com.example.sparkpowers.entity.BallistaBossEntity> BALLISTA_BOSS;
    public static Item BALLISTA_EGG;

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    public void onInitialize() {
        Registry.register((Registry)Registries.SOUND_EVENT, (Identifier)SparkPowers.id("awakened"), (Object)AWAKENED_SOUND);
        Registry.register((Registry)Registries.SOUND_EVENT, (Identifier)SparkPowers.id("fire_shoot"), (Object)FIRE_SOUND);
        SELECTOR = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("selector"), (Object)((Object)new SelectorItem(new Item.Settings().maxCount(1))));
        ABILITY = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("ability"), (Object)((Object)new AbilityItem(new Item.Settings().maxCount(1))));
        ICON_STAFF = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("icon_staff"), (Object)new com.example.sparkpowers.item.IconStaffItem(new Item.Settings().maxCount(1)));
        NOTE_STAFF = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("note_staff"), (Object)new com.example.sparkpowers.item.NoteStaffItem(new Item.Settings().maxCount(1)));
        COMMAND_STAFF = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("command_staff"), (Object)new com.example.sparkpowers.item.CommandStaffItem(new Item.Settings().maxCount(1)));
        VIRA_BLADE = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("vira_blade"), (Object)((Object)new ViraBladeItem(new Item.Settings().maxCount(1))));
        ALAN_CURSOR = (Item)Registry.register((Registry)Registries.ITEM, (Identifier)SparkPowers.id("alan_cursor"), (Object)((Object)new AlanCursorItem(new Item.Settings().maxCount(1))));
        GLITCH_SPIDER = (EntityType)Registry.register((Registry)Registries.ENTITY_TYPE, (Identifier)SparkPowers.id("glitch_spider"), (Object)FabricEntityTypeBuilder.create((SpawnGroup)SpawnGroup.MONSTER, GlitchSpiderEntity::new).dimensions(EntityDimensions.fixed((float)1.4f, (float)0.9f)).build());
        FabricDefaultAttributeRegistry.register(GLITCH_SPIDER, (DefaultAttributeContainer.Builder)GlitchSpiderEntity.createAttributes());
        BALLISTA_BOSS = Registry.register(Registries.ENTITY_TYPE, SparkPowers.id("ballista_boss"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, com.example.sparkpowers.entity.BallistaBossEntity::new).dimensions(EntityDimensions.fixed(0.8f, 2.0f)).build());
        FabricDefaultAttributeRegistry.register(BALLISTA_BOSS, com.example.sparkpowers.entity.BallistaBossEntity.createAttributes());
        BALLISTA_EGG = Registry.register(Registries.ITEM, SparkPowers.id("ballista_spawn_egg"), new net.minecraft.item.SpawnEggItem(BALLISTA_BOSS, 0x1e1e24, 0xd62828, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add((ItemConvertible)SELECTOR);
            entries.add((ItemConvertible)ABILITY);
            entries.add((ItemConvertible)VIRA_BLADE);
            entries.add((ItemConvertible)COMMAND_STAFF);
            entries.add((ItemConvertible)ICON_STAFF);
            entries.add((ItemConvertible)NOTE_STAFF);
            entries.add((ItemConvertible)BALLISTA_EGG);
            entries.add((ItemConvertible)ALAN_CURSOR);
        });
        ServerTickEvents.END_SERVER_TICK.register(Powers::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(Powers::allowDamage);
        ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> Powers.onJoin(h.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((o, n, a) -> Powers.onRespawn(n));
        ServerLifecycleEvents.SERVER_STOPPED.register(srv -> Powers.clear());
    }

    static {
        AWAKENED_SOUND = SoundEvent.of((Identifier)SparkPowers.id("awakened"));
        FIRE_SOUND = SoundEvent.of((Identifier)SparkPowers.id("fire_shoot"));
    }
}

