package com.noithat.util;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Utility to build exact VoxelShapes from Blockbench / JSON element bounds (0..16 pixel coordinates)
 * and automatically rotate them around the Y axis for NORTH, EAST, SOUTH, and WEST.
 */
public final class VoxelShapeUtil {

    private VoxelShapeUtil() {}

    public static VoxelShape rotateCuboid(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            Direction direction) {
        return switch (direction) {
            case NORTH -> Block.box(minX, minY, minZ, maxX, maxY, maxZ);
            case EAST -> Block.box(16.0 - maxZ, minY, minX, 16.0 - minZ, maxY, maxX);
            case SOUTH -> Block.box(16.0 - maxX, minY, 16.0 - maxZ, 16.0 - minX, maxY, 16.0 - minZ);
            case WEST -> Block.box(minZ, minY, 16.0 - maxX, maxZ, maxY, 16.0 - minX);
            default -> Block.box(minX, minY, minZ, maxX, maxY, maxZ);
        };
    }

    public static VoxelShape combineRotated(Direction direction, double[]... boxes) {
        if (boxes.length == 0) {
            return Shapes.empty();
        }
        VoxelShape combined = Shapes.empty();
        for (double[] b : boxes) {
            if (b.length != 6) {
                throw new IllegalArgumentException("Expected 6 coordinates [minX, minY, minZ, maxX, maxY, maxZ]");
            }
            combined = Shapes.or(combined, rotateCuboid(b[0], b[1], b[2], b[3], b[4], b[5], direction));
        }
        return combined.optimize();
    }

    public static Map<Direction, VoxelShape> buildHorizontalShapes(double[]... northBoxes) {
        EnumMap<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            map.put(dir, combineRotated(dir, northBoxes));
        }
        return map;
    }

    public static double[] box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new double[]{minX, minY, minZ, maxX, maxY, maxZ};
    }
}
