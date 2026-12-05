package dev.plumajb.godeye;

/** Pure rotation math. Minecraft convention: yaw 0 = +Z (south), yaw -90 = +X (east); pitch -90 = straight up. Degrees. */
public final class Rotations {
    private Rotations() {}

    public static float wrap(float deg) {
        deg %= 360f;
        if (deg >= 180f) deg -= 360f;
        if (deg < -180f) deg += 360f;
        return deg;
    }

    public static float yawTo(double dx, double dz) {
        return (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
    }

    public static float pitchTo(double dx, double dy, double dz) {
        return (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
    }

    /** Moves current toward target along the shortest arc: fraction `factor` of the gap, at most `maxStep` degrees. */
    public static float approach(float current, float target, float factor, float maxStep) {
        float delta = wrap(target - current);
        float step = Math.max(-maxStep, Math.min(maxStep, delta * Math.min(1f, Math.max(0f, factor))));
        return current + step;
    }
}
