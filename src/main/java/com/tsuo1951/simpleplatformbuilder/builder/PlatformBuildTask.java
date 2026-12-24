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

    private final int sizeX, sizeZ;
    private int side = 1;
    private int cursor, placed;

    public PlatformBuildTask(int x, int z, int cursor, int placed) {
        if (x < 1 || x > MAX_SIZE || z < 1 || z > MAX_SIZE
                || cursor < 0 || cursor > x * z || placed < 0 || placed > cursor) {
            throw new IllegalArgumentException("Invalid platform or progress");
        }
        this.sizeX = x;
        this.sizeZ = z;
        this.cursor = cursor;
        this.placed = placed;
    }

    public static int edgeCount(int x, int z) {
        return x * z - Math.max(0, x - 2) * Math.max(0, z - 2);
    }

    public int cursor() { return cursor; }
    public int placed() { return placed; }

    // Each expansion adds one column and/or one row, alternating sides.
    // A full axis of length 12 spans -5..+6, while 11 spans -5..+5.
    private static int newOffset(int length) {
        return (length & 1) == 0 ? length / 2 : -(length / 2);
    }

    private int area(int length) {
        return Math.min(sizeX, length) * Math.min(sizeZ, length);
    }

    public Result tick(Target target) {
        int limit = Math.min(cursor + MAX_CHECKS, sizeX * sizeZ);
        int budget = BLOCKS_PER_TICK;
        while (cursor < limit && budget > 0) {
            // Reconstruct the current expansion from the saved cursor, even after a reload.
            while (cursor >= area(side)) side++;
            int index = cursor - area(side - 1);
            int columnLength = side <= sizeX ? Math.min(sizeZ, side - 1) : 0;
            int dx, dz;
            if (index < columnLength) {
                dx = newOffset(side);
                dz = index - (columnLength - 1) / 2;
            } else {
                int rowLength = Math.min(sizeX, side);
                dx = index - columnLength - (rowLength - 1) / 2;
                dz = newOffset(side);
            }
            int x = dx + (sizeX - 1) / 2;
            int z = dz + (sizeZ - 1) / 2;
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
