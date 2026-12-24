package com.tsuo1951.simpleplatformbuilder.builder;

/** Geometry and scheduling only. The server owns inventory and world operations. */
public final class PlatformBuildTask {
    public static final int MAX_SIZE = 256;
    public static final int BLOCKS_PER_TICK = 50;
    private static final int MAX_CHECKS = 200;

    public enum Result { PLACED, OCCUPIED, NEED_MAIN, NEED_EDGE, CHUNK, ENTITY, DENIED, OUTSIDE, DONE, RUNNING }

    @FunctionalInterface
    public interface Target {
        Result visit(int dx, int dz, boolean edge);
    }

    private final int sizeX, sizeZ, stepX, stepZ;
    private int cursor, placed;

    public PlatformBuildTask(int x, int z, int stepX, int stepZ, int cursor, int placed) {
        if (x < 1 || x > MAX_SIZE || z < 1 || z > MAX_SIZE
                || stepX < -1 || stepX > 1 || stepZ < -1 || stepZ > 1
                || Math.abs(stepX) + Math.abs(stepZ) != 1
                || cursor < 0 || cursor > x * z || placed < 0 || placed > cursor) {
            throw new IllegalArgumentException("Invalid platform or progress");
        }
        this.sizeX = x;
        this.sizeZ = z;
        this.stepX = stepX;
        this.stepZ = stepZ;
        this.cursor = cursor;
        this.placed = placed;
    }

    public static int edgeCount(int x, int z) {
        return x * z - Math.max(0, x - 2) * Math.max(0, z - 2);
    }

    public int cursor() { return cursor; }
    public int placed() { return placed; }

    public Result tick(Target target) {
        int limit = Math.min(cursor + MAX_CHECKS, sizeX * sizeZ);
        int budget = BLOCKS_PER_TICK;
        while (cursor < limit && budget > 0) {
            // Visit nearest rows first. For even widths the extra column is on the positive axis.
            int x = stepX == 0 ? cursor % sizeX : cursor / sizeZ;
            int z = stepZ == 0 ? cursor % sizeZ : cursor / sizeX;
            int dx = stepX == 0 ? x - (sizeX - 1) / 2 : stepX * (x + 1);
            int dz = stepZ == 0 ? z - (sizeZ - 1) / 2 : stepZ * (z + 1);
            boolean edge = x == 0 || z == 0 || x == sizeX - 1 || z == sizeZ - 1;
            Result result = target.visit(dx, dz, edge);
            if (result == Result.PLACED) {
                placed++;
                budget--;
            } else if (result != Result.OCCUPIED) {
                return result; // Retry this exact cell when the obstruction is resolved.
            }
            cursor++;
        }
        return cursor == sizeX * sizeZ ? Result.DONE : Result.RUNNING;
    }
}
