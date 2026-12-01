package io.github.rollylindenshnizzer.nexuscore.api.time;

public final class NexusStagedTimer {
    private NexusStagedTimer() {
    }

    public static int clampElapsed(int elapsed, int maximum) {
        if (maximum < 0) throw new IllegalArgumentException("Negative duration");
        return Math.max(0, Math.min(elapsed, maximum));
    }

    public static int advance(int elapsed, int maximum) {
        int value = clampElapsed(elapsed, maximum);
        return value < maximum ? value + 1 : value;
    }

    public static boolean reached(int elapsed, int initialDelay, int interval, int index) {
        if (initialDelay < 0 || interval < 0 || index < 0) throw new IllegalArgumentException("Negative delay");
        return elapsed >= (long) initialDelay + (long) interval * index;
    }

    public static double angle(double seconds, double degreesPerSecond) {
        double degrees = (seconds * degreesPerSecond) % 360.0;
        return Math.toRadians(degrees < 0 ? degrees + 360.0 : degrees);
    }
}
