package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Speed (fixed horizontal speed) and Strafe (air control that keeps the current horizontal speed). */
public final class Speed {
    private Speed() {}

    public static void tick(Minecraft mc) {
        Config c = Config.get();
        if (!c.speedEnabled && !c.strafeEnabled) return;
        LocalPlayer p = mc.player;
        if (p == null || mc.screen != null) return;
        if (p.isInWater() || p.isInLava() || p.onClimbable() || p.isPassenger()
                || p.getAbilities().flying || p.isFallFlying() || p.isSpectator()) return;

        Options o = mc.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double left = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        double[] dir = Movement.direction(p.getYRot(), forward, left);
        if (dir == null) return;

        Vec3 v = p.getDeltaMovement();
        boolean air = !p.onGround();
        double magnitude;
        if (c.speedEnabled && (!air || c.speedInAir)) magnitude = c.speedValue;
        else if (air && c.strafeEnabled) magnitude = Math.hypot(v.x, v.z);
        else return;
        if (!Double.isFinite(magnitude) || magnitude < 1e-4) return;

        p.setDeltaMovement(dir[0] * magnitude, v.y, dir[1] * magnitude);
    }
}
