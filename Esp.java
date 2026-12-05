package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/** Highlight through walls using the client-side glowing flag. Outline colour is the entity's team colour (white without a team). */
public final class Esp {
    private Esp() {}

    private static final Set<Integer> highlighted = new HashSet<>();

    public static void tick(Minecraft mc) {
        Config c = Config.get();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) { highlighted.clear(); return; }

        Set<Integer> wanted = new HashSet<>();
        if (c.espEnabled) {
            double rangeSq = c.espRange * c.espRange;
            for (Entity e : level.entitiesForRendering()) {
                if (!(e instanceof LivingEntity le) || le == mc.player || e instanceof ArmorStand) continue;
                if (!le.isAlive() || le.isRemoved()) continue;
                boolean isPlayer = le instanceof Player;
                boolean isHostile = le instanceof Enemy;
                if (isPlayer ? !c.espPlayers : (isHostile ? !c.espHostile : !c.espPassive)) continue;
                if (le.distanceToSqr(mc.player) > rangeSq) continue;
                le.setGlowingTag(true);
                wanted.add(le.getId());
            }
        }

        for (Iterator<Integer> it = highlighted.iterator(); it.hasNext(); ) {
            int id = it.next();
            if (wanted.contains(id)) continue;
            Entity e = level.getEntity(id);
            if (e instanceof LivingEntity le && !le.hasEffect(MobEffects.GLOWING)) le.setGlowingTag(false);
            it.remove();
        }
        highlighted.addAll(wanted);
    }
}
