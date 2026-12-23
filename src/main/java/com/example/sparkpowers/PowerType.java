/*
 * Decompiled with CFR 0.152.
 */
package com.example.sparkpowers;

public enum PowerType {
    NONE("Normal"),
    VOLTIX("The Second Coming"),
    PYRRA("The Chosen One"),
    UMBREX("The Dark Lord"),
    VICTIM("Victim (H4CK3R)"),
    AGENT("Agent"),
    KING("King Orange"),
    RED("Red"),
    YELLOW("Yellow"),
    BLUE("Blue"),
    GREEN("Green");

    private final String title;

    private PowerType(String t) {
        this.title = t;
    }

    public String getTitle() {
        return this.title;
    }

    public PowerType next() {
        return PowerType.values()[(this.ordinal() + 1) % PowerType.values().length];
    }
}

