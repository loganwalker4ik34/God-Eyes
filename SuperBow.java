package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.item.Items;

/**
 * Extra-packet trick sent just before a bow is released. The vanilla server computes arrow damage; the client cannot set it.
 * Whether this has any effect on a given Spigot build is NOT verified.
 */
public final class SuperBow {
    private SuperBow() {}

    /** Call at the START of a client tick, before the game processes the use-key release. */
    public static void tick(Minecraft mc) {
        Config c = Config.get();
        if (!c.superBow) return;
        LocalPlayer p = mc.player;
        if (p == null || mc.screen != null) return;
        if (!p.isUsingItem() || !p.getUseItem().is(Items.BOW)) return;
        if (mc.options.keyUse.isDown()) return;
        if (c.superBowFullDrawOnly && p.getTicksUsingItem() < 20) return;

        int extra = (int) Math.round((c.superBowMultiplier - 1.0) * c.superBowPacketsPerStep);
        if (extra <= 0) return;

        ClientPacketListener net = p.connection;
        boolean wasSprinting = p.isSprinting();
        net.send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
        for (int i = 0; i < extra; i++) {
            net.send(new ServerboundMovePlayerPacket.Pos(p.getX(), p.getY() + 1.0e-10, p.getZ(), p.onGround(), p.horizontalCollision));
        }
        if (!wasSprinting) {
            net.send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
        }
    }
}
