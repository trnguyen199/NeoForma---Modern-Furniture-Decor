package com.noithat.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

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

    public enum SofaShape implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right"),
        CORNER_LEFT("corner_left"),
        CORNER_RIGHT("corner_right");

        private final String name;

        SofaShape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum ConnectShape implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right");

        private final String name;

        ConnectShape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum CurtainSide implements StringRepresentable {
        SINGLE("single"),
        LEFT("left"),
        RIGHT("right");

        private final String name;

        CurtainSide(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum RackOrientation implements StringRepresentable {
        HORIZONTAL("horizontal"),
        VERTICAL("vertical");

        private final String name;

        RackOrientation(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
