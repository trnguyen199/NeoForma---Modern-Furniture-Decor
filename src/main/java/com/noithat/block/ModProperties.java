package com.noithat.block;

import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.DyeColor;
import net.minecraft.util.StringIdentifiable;

/**
 * Shared BlockState properties allowing decor, seating, lamps, curtains, and sinks
 * to persist all visual and interactive states without any BlockEntity overhead.
 */
public final class ModProperties {

    private ModProperties() {}

    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty LIT = BooleanProperty.of("lit");
    public static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    public static final BooleanProperty HAS_MAIL = BooleanProperty.of("has_mail");
    public static final BooleanProperty WATER_FILLED = BooleanProperty.of("water_filled");
    public static final IntProperty BOOKS = IntProperty.of("books", 0, 4);

    public static final EnumProperty<SofaShape> SOFA_SHAPE = EnumProperty.of("shape", SofaShape.class);
    public static final EnumProperty<ConnectShape> CONNECT_SHAPE = EnumProperty.of("shape", ConnectShape.class);
    public static final EnumProperty<CurtainSide> CURTAIN_SIDE = EnumProperty.of("side", CurtainSide.class);
    public static final EnumProperty<RackOrientation> RACK_ORIENTATION = EnumProperty.of("orientation", RackOrientation.class);

    public enum SofaShape implements StringIdentifiable {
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
        public String asString() {
            return name;
        }
    }

    public enum ConnectShape implements StringIdentifiable {
        SINGLE("single"),
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right");

        private final String name;

        ConnectShape(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return name;
        }
    }

    public enum CurtainSide implements StringIdentifiable {
        SINGLE("single"),
        LEFT("left"),
        RIGHT("right");

        private final String name;

        CurtainSide(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return name;
        }
    }

    public enum RackOrientation implements StringIdentifiable {
        HORIZONTAL("horizontal"),
        VERTICAL("vertical");

        private final String name;

        RackOrientation(String name) {
            this.name = name;
        }

        @Override
        public String asString() {
            return name;
        }
    }
}
