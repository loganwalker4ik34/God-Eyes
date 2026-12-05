package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class KillAura {
    private KillAura() {}

    public static void tick(Minecraft mc) {
        Config c = Config.get();
        if (!c.killAura) return;
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        MultiPlayerGameMode gm = mc.gameMode;
        if (p == null || level == null || gm == null || mc.screen != null) return;
        if (!p.isAlive() || p.isSpectator()) return;

        LivingEntity target = pickTarget(p, level, c);
        if (target == null) return;

        Vec3 eye = p.getEyePosition();
        Vec3 aim = target.getBoundingBox().getCenter();
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        float wantYaw = Rotations.yawTo(dx, dz);
        float wantPitch = Mth.clamp(Rotations.pitchTo(dx, dy, dz), -90f, 90f);

        p.setYRot(Rotations.approach(p.getYRot(), wantYaw, (float) c.rotationSpeed, (float) c.maxTurnPerTick));
        p.setXRot(Mth.clamp(Rotations.approach(p.getXRot(), wantPitch, (float) c.rotationSpeed, (float) c.maxTurnPerTick), -90f, 90f));

        float errYaw = Math.abs(Rotations.wrap(wantYaw - p.getYRot()));
        float errPitch = Math.abs(wantPitch - p.getXRot());
        if (errYaw > c.attackAngle || errPitch > c.attackAngle) return;
        if (p.getAttackStrengthScale(0.5f) < c.cooldownThreshold) return;

        MaceSwitcher.Swap swap = MaceSwitcher.begin(mc);
        try {
            gm.attack(p, target);
            p.swing(InteractionHand.MAIN_HAND);
        } finally {
            if (swap != null) swap.restore();
        }
    }

    private static LivingEntity pickTarget(LocalPlayer p, ClientLevel level, Config c) {
        Vec3 eye = p.getEyePosition();
        double rangeSq = c.range * c.range;
        double halfFov = c.fov / 2.0;
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || le == p || e instanceof ArmorStand) continue;
            if (!le.isAlive() || le.isSpectator() || le.isRemoved()) continue;
            if (le.isInvisible() && !c.targetInvisible) continue;

            boolean isPlayer = le instanceof Player;
            boolean isHostile = le instanceof Enemy;
            if (isPlayer ? !c.targetPlayers : (isHostile ? !c.targetHostile : !c.targetPassive)) continue;

            double distSq = le.getBoundingBox().distanceToSqr(eye);
            if (distSq > rangeSq) continue;
            if (!c.throughWalls && !p.hasLineOfSight(le)) continue;

            if (c.fov < 360.0) {
                Vec3 m = le.getBoundingBox().getCenter();
                float yaw = Rotations.yawTo(m.x - eye.x, m.z - eye.z);
                if (Math.abs(Rotations.wrap(yaw - p.getYRot())) > halfFov) continue;
            }

            double score = c.priority == 1 ? le.getHealth() : distSq;
            if (score < bestScore) { bestScore = score; best = le; }
        }
        return best;
    }
}
