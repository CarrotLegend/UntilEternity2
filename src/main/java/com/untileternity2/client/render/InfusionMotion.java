package com.untileternity2.client.render;

class InfusionMotion {
    static final double ITEM_HEIGHT = 1.25;
    private static final int TURN_TICKS = 80;
    private static final int BEAM_TICKS = 18;

    static float rotationDegrees(long time, float partialTick) {
        return -360.0F * (Math.floorMod(time, TURN_TICKS) + partialTick) / TURN_TICKS;
    }

    static float beamStrength(long time, float partialTick, long start) {
        if (start < 0 || time < start || time - start >= BEAM_TICKS) {
            return 0.0F;
        }

        float age = time - start + partialTick;
        return Math.min(1.0F, Math.min((age + 1.0F) / 3.0F, (BEAM_TICKS - age) / 7.0F));
    }
}
