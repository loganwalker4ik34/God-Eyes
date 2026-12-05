package dev.plumajb.godeye;

/** Pure input-to-direction math. Yaw in degrees, yaw 0 = +Z; forward = (-sin, cos), left = (cos, sin). */
public final class Movement {
    private Movement() {}

    /** Unit horizontal direction {x, z} for forward (+1/-1/0) and left (+1/-1/0) input, or null when there is no input. */
    public static double[] direction(float yawDeg, double forward, double left) {
        if (forward == 0.0 && left == 0.0) return null;
        double yaw = Math.toRadians(yawDeg);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double x = forward * -sin + left * cos;
        double z = forward * cos + left * sin;
        double len = Math.hypot(x, z);
        return new double[] { x / len, z / len };
    }
}
