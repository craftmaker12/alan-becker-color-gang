/*
 * Decompiled with CFR 0.152.
 */
package com.example.sparkpowers.client;

import com.example.sparkpowers.PowerType;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientPowers {
    public static final Map<UUID, Info> PLAYERS = new HashMap<UUID, Info>();

    private ClientPowers() {
    }

    public record Info(PowerType type, boolean awakened, boolean flying) {
    }
}

