/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.PersistentState
 *  net.minecraft.world.World
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.server.MinecraftServer
 */
package com.example.sparkpowers;

import com.example.sparkpowers.PowerType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;

public class PowerSaveState
extends PersistentState {
    public final Map<UUID, PowerType> saved = new HashMap<UUID, PowerType>();

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound p = new NbtCompound();
        this.saved.forEach((u, t) -> p.putString(u.toString(), t.name()));
        nbt.put("Players", (NbtElement)p);
        return nbt;
    }

    public static PowerSaveState fromNbt(NbtCompound tag) {
        PowerSaveState s = new PowerSaveState();
        NbtCompound p = tag.getCompound("Players");
        for (String k : p.getKeys()) {
            s.saved.put(UUID.fromString(k), PowerType.valueOf(p.getString(k)));
        }
        return s;
    }

    public static PowerSaveState get(MinecraftServer srv) {
        return (PowerSaveState)srv.getWorld(World.OVERWORLD).getPersistentStateManager().getOrCreate(PowerSaveState::fromNbt, PowerSaveState::new, "sparkpowers_v1");
    }
}

