package com.noithat;

import net.minecraft.item.DyeColor;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.IStringSerializable;

public final class ModProperties {
    private ModProperties() {}

    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");
    public static final BooleanProperty HAS_MAIL = BooleanProperty.create("has_mail");
    public static final BooleanProperty WATER_FILLED = BooleanProperty.create("water_filled");
    public static final IntegerProperty BOOKS = IntegerProperty.create("books", 0, 4);

    public static final EnumProperty<SofaShape> SOFA_SHAPE = EnumProperty.create("shape", SofaShape.class);
    public static final EnumProperty<ConnectShape> CONNECT_SHAPE = EnumProperty.create("shape", ConnectShape.class);
    public static final EnumProperty<CurtainSide> CURTAIN_SIDE = EnumProperty.create("side", CurtainSide.class);
    public static final EnumProperty<RackOrientation> RACK_ORIENTATION = EnumProperty.create("orientation", RackOrientation.class);
    public static final EnumProperty<SidePart> SIDE_PART = EnumProperty.create("side_part", SidePart.class);

    public enum SofaShape implements IStringSerializable {
        SINGLE("single"), LEFT("left"), MIDDLE("middle"), RIGHT("right"), CORNER_LEFT("corner_left"), CORNER_RIGHT("corner_right");
        private final String n;
        SofaShape(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
    }

    public enum ConnectShape implements IStringSerializable {
        SINGLE("single"), LEFT("left"), MIDDLE("middle"), RIGHT("right");
        private final String n;
        ConnectShape(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
    }

    public enum CurtainSide implements IStringSerializable {
        SINGLE("single"), LEFT("left"), RIGHT("right");
        private final String n;
        CurtainSide(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
    }

    public enum RackOrientation implements IStringSerializable {
        HORIZONTAL("horizontal"), VERTICAL("vertical");
        private final String n;
        RackOrientation(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
    }

    public enum SidePart implements IStringSerializable {
        LEFT("left"), RIGHT("right");
        private final String n;
        SidePart(String n) { this.n = n; }
        @Override public String getSerializedName() { return n; }
    }

    public static int getTintColor(DyeColor color) {
        if (color == null) return 0xFFFFFF;
        float[] rgb = color.getTextureDiffuseColors();
        int r = Math.min(255, Math.max(0, (int) (rgb[0] * 255.0f)));
        int g = Math.min(255, Math.max(0, (int) (rgb[1] * 255.0f)));
        int b = Math.min(255, Math.max(0, (int) (rgb[2] * 255.0f)));
        return (r << 16) | (g << 8) | b;
    }
}
