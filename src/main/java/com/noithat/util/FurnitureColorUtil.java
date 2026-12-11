package com.noithat.util;

import net.minecraft.util.DyeColor;

/**
 * Curated warm interior color palette for dyeable furniture blocks and the paintbrush tool.
 * Using BlockState DyeColor + tintindex=0 avoids creating 16 separate BlockEntities or 16 texture sets.
 */
public final class FurnitureColorUtil {

    private FurnitureColorUtil() {}

    public static int getTintColor(DyeColor color) {
        return switch (color) {
            case WHITE -> 0xF5F2EB;
            case ORANGE -> 0xD97B3A;
            case MAGENTA -> 0xB54C93;
            case LIGHT_BLUE -> 0x6AA9D6;
            case YELLOW -> 0xE2BA42;
            case LIME -> 0x7EB844;
            case PINK -> 0xDF8AA6;
            case GRAY -> 0x565B61;
            case LIGHT_GRAY -> 0xA8ACA8;
            case CYAN -> 0x35828E;
            case PURPLE -> 0x7A49A5;
            case BLUE -> 0x3D5BA3;
            case BROWN -> 0x7A5033;
            case GREEN -> 0x4E7A3E;
            case RED -> 0xAE3838;
            case BLACK -> 0x2B2B30;
        };
    }

    public static DyeColor nextColor(DyeColor current) {
        DyeColor[] values = DyeColor.values();
        return values[(current.ordinal() + 1) % values.length];
    }

    public static String getTranslationKey(DyeColor color) {
        return "color.minecraft." + color.getName();
    }
}
