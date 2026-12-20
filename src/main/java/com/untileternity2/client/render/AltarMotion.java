package com.untileternity2.client.render;

class AltarMotion {
    static final double RADIUS = 0.48;
    static final int ROTATION_TICKS = 120;
    static final int BEAM_TICKS = 14;
    private static final double TAU = 2.0 * Math.PI;

    static double angle(long ticks, float partialTick, int index, int count) {
        double turn = (Math.floorMod(ticks, ROTATION_TICKS) + (double) partialTick) / ROTATION_TICKS;
        return TAU * (turn + (double) index / count);
    }

    static double x(double angle) {
        return 0.5 + RADIUS * Math.sin(angle);
    }

    static double y(double angle) {
        return 1.5 + 0.035 * Math.sin(3.0 * angle);
    }

    static double z(double angle) {
        return 0.5 - RADIUS * Math.cos(angle);
    }

    static float beamStrength(long ticks, float partialTick, long start) {
        if (start < 0 || ticks < start || ticks - start >= BEAM_TICKS) {
            return 0.0F;
        }
        float age = ticks - start + partialTick;
        return Math.min(1.0F, Math.min((age + 1.0F) / 3.0F, (BEAM_TICKS - age) / 6.0F));
    }
}
