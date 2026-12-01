package io.github.rollylindenshnizzer.nexuscore.api.client.render;

import net.minecraft.world.phys.Vec3;

public final class NexusOrbitalMotion {
    private NexusOrbitalMotion() {
    }

    public static double smoothstep(double value) {
        double fraction = Math.max(0.0, Math.min(1.0, value));
        return fraction * fraction * (3.0 - 2.0 * fraction);
    }

    public static double smootherstep(double value) {
        double t = Math.max(0.0, Math.min(1.0, value));
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    public static Vec3 liftedToOrbit(Vec3 origin, Vec3 destination, double progress, double height) {
        double t = Math.max(0.0, Math.min(1.0, progress));
        double horizontal = smootherstep(Math.max(0.0, (t - 0.12) / 0.88));
        double vertical = smootherstep(t);
        Vec3 travel = new Vec3(origin.x + (destination.x - origin.x) * horizontal, origin.y + (destination.y - origin.y) * vertical, origin.z + (destination.z - origin.z) * horizontal);
        return travel.add(0.0, Math.sin(Math.PI * vertical) * height, 0.0);
    }

    public static Vec3 circular(Vec3 center, double radius, double angle, double elevation) {
        return center.add(Math.cos(angle) * radius, elevation, Math.sin(angle) * radius);
    }

    public static Vec3 risingToOrbit(Vec3 origin, Vec3 destination, double progress, double lift) {
        double t = smoothstep(progress);
        double elevation = Math.sin(Math.PI * t) * lift;
        return origin.lerp(destination, t).add(0.0, elevation, 0.0);
    }

    public static double bob(double tick, double speed, double amplitude) {
        return Math.sin(tick * speed) * amplitude;
    }
}
