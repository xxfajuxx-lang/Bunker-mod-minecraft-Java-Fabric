package de.nuclearwinter.conduit;

import net.minecraft.ChatFormatting;

public enum ConduitType {
    POWER(ChatFormatting.YELLOW),
    OXYGEN(ChatFormatting.AQUA),
    WATER(ChatFormatting.BLUE),
    EXHAUST(ChatFormatting.GRAY),
    FLUID(ChatFormatting.DARK_PURPLE);

    public final ChatFormatting color;

    ConduitType(ChatFormatting color) {
        this.color = color;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
