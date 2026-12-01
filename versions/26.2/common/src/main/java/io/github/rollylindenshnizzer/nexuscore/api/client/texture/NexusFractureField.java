package io.github.rollylindenshnizzer.nexuscore.api.client.texture;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class NexusFractureField {
    private final List<Segment> segments;

    public NexusFractureField(long seed, int branches, int steps) {
        Random random = new Random(seed);
        segments = new ArrayList<>();
        for (int i = 0; i < branches; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double x = .5 + (random.nextDouble() - .5) * .12;
            double y = .5 + (random.nextDouble() - .5) * .12;
            double length = 0;
            double scale = .65 / steps;
            for (int j = 0; j < steps; j++) {
                angle += (random.nextDouble() - .5) * 1.15;
                double nx = x + Math.cos(angle) * scale * (.6 + random.nextDouble());
                double ny = y + Math.sin(angle) * scale * (.6 + random.nextDouble());
                double distance = Math.hypot(nx - x, ny - y);
                segments.add(new Segment(x, y, nx, ny, .04 + (j + 1.0) / steps * .5, distance));
                x = nx;
                y = ny;
                length += distance;
                if (j == steps / 2 && i % 2 == 0) angle += (random.nextBoolean() ? 1 : -1) * .8;
            }
        }
    }

    public Sample sample(double x, double y, double progress) {
        double distance = Double.POSITIVE_INFINITY;
        double emergence = 1;
        for (Segment segment : segments) {
            double vx = segment.x2 - segment.x1;
            double vy = segment.y2 - segment.y1;
            double t = Math.max(0, Math.min(1, ((x - segment.x1) * vx + (y - segment.y1) * vy) / Math.max(1e-9, vx * vx + vy * vy)));
            double nearest = Math.hypot(x - segment.x1 - t * vx, y - segment.y1 - t * vy);
            if (nearest < distance) {
                distance = nearest;
                emergence = segment.start + (t * .5 / Math.max(1, segments.size()));
            }
        }
        double noise = (Math.sin(x * 113.73 + y * 52.81) + Math.sin(x * 73.19 - y * 147.17)) * .0025;
        double spread = Math.pow(Math.max(0, progress), 1.75) * .8 + noise;
        boolean line = progress > emergence && distance < .013;
        double reveal = Math.max(0, Math.min(1, (spread - distance) * 130));
        return new Sample(distance, line, reveal);
    }

    public record Sample(double distance, boolean openCrack, double reveal) {
    }

    private record Segment(double x1, double y1, double x2, double y2, double start, double length) {
    }
}
