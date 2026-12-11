package com.noithat.util;

import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.EnumMap;
import java.util.Map;

/**
 * Utility to build exact VoxelShapes from Blockbench / JSON element bounds (0..16 pixel coordinates)
 * and automatically rotate them around the Y axis for NORTH, EAST, SOUTH, and WEST.
 *
 * <p>All shapes are precomputed once at class load time so runtime outline/collision lookups
 * are zero-allocation O(1) map reads.
 */
public final class VoxelShapeUtil {

    private VoxelShapeUtil() {}

    /**
     * Rotates a single Blockbench cuboid (defined facing NORTH in 0..16 space) to the target horizontal direction.
     */
    public static VoxelShape rotateCuboid(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            Direction direction) {
        return switch (direction) {
            case NORTH -> Block.createCuboidShape(minX, minY, minZ, maxX, maxY, maxZ);
            case EAST -> Block.createCuboidShape(16.0 - maxZ, minY, minX, 16.0 - minZ, maxY, maxX);
            case SOUTH -> Block.createCuboidShape(16.0 - maxX, minY, 16.0 - maxZ, 16.0 - minX, maxY, 16.0 - minZ);
            case WEST -> Block.createCuboidShape(minZ, minY, 16.0 - maxX, maxZ, maxY, 16.0 - minX);
            default -> Block.createCuboidShape(minX, minY, minZ, maxX, maxY, maxZ);
        };
    }

    /**
     * Combines an array of [minX, minY, minZ, maxX, maxY, maxZ] boxes (facing NORTH)
     * into one VoxelShape rotated to the given direction.
     */
    public static VoxelShape combineRotated(Direction direction, double[]... boxes) {
        if (boxes.length == 0) {
            return VoxelShapes.empty();
        }
        VoxelShape combined = VoxelShapes.empty();
        for (double[] b : boxes) {
            if (b.length != 6) {
                throw new IllegalArgumentException("Expected 6 coordinates [minX, minY, minZ, maxX, maxY, maxZ]");
            }
            combined = VoxelShapes.union(
                    combined,
                    rotateCuboid(b[0], b[1], b[2], b[3], b[4], b[5], direction)
            );
        }
        return combined.simplify();
    }

    /**
     * Precomputes a 4-way Direction -> VoxelShape map from a list of NORTH-facing Blockbench boxes.
     */
    public static Map<Direction, VoxelShape> buildHorizontalShapes(double[]... northBoxes) {
        EnumMap<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.Type.HORIZONTAL) {
            map.put(dir, combineRotated(dir, northBoxes));
        }
        return map;
    }

    /**
     * Convenience helper to create a 6-element box array.
     */
    public static double[] box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new double[]{minX, minY, minZ, maxX, maxY, maxZ};
    }
}
