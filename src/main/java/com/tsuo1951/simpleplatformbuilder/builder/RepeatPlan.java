package com.tsuo1951.simpleplatformbuilder.builder;

/** Each count includes the original platform. */
public record RepeatPlan(int repeatX, int repeatZ) {
    public static final RepeatPlan SINGLE = new RepeatPlan(1, 1);
    public static final int FIELDS = 2;

    public RepeatPlan {
        repeatX = Math.max(1, Math.min(16, repeatX));
        repeatZ = Math.max(1, Math.min(16, repeatZ));
    }

    public int count() { return repeatX * repeatZ; }

    public int value(int field) {
        return switch (field) {
            case 0 -> repeatX;
            case 1 -> repeatZ;
            default -> throw new IllegalArgumentException("Unknown axis");
        };
    }

    public RepeatPlan adjust(int field, int delta) {
        return new RepeatPlan(repeatX + (field == 0 ? delta : 0),
                repeatZ + (field == 1 ? delta : 0));
    }
}
