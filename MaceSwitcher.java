package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** Puts a mace in the main hand while falling, and can put the previous item back. */
public final class MaceSwitcher {
    private MaceSwitcher() {}

    private static Swap pending;

    public static final class Swap {
        private final Minecraft mc;
        private final int previousHotbarSlot;   // restored for hotbar swaps, -1 otherwise
        private final int inventorySlot;        // menu slot swapped in, -1 otherwise
        private final int hotbarButton;         // hotbar index used for the inventory swap
        private boolean closed;

        private Swap(Minecraft mc, int previousHotbarSlot, int inventorySlot, int hotbarButton) {
            this.mc = mc;
            this.previousHotbarSlot = previousHotbarSlot;
            this.inventorySlot = inventorySlot;
            this.hotbarButton = hotbarButton;
        }

        public void restore() {
            if (closed) return;
            closed = true;
            LocalPlayer p = mc.player;
            MultiPlayerGameMode gm = mc.gameMode;
            if (p == null || gm == null) return;
            if (previousHotbarSlot >= 0) {
                p.getInventory().setSelectedSlot(previousHotbarSlot);
            } else if (inventorySlot >= 0) {
                gm.handleInventoryMouseClick(p.inventoryMenu.containerId, inventorySlot, hotbarButton, ClickType.SWAP, p);
            }
        }
    }

    /** Returns a Swap to restore later, or null when no switch is needed or possible. */
    public static Swap begin(Minecraft mc) {
        Config c = Config.get();
        LocalPlayer p = mc.player;
        MultiPlayerGameMode gm = mc.gameMode;
        if (!c.autoMace || p == null || gm == null) return null;
        if (p.onGround() || p.isInWater() || p.isInLava()) return null;
        double fall = p.fallDistance;
        if (fall < c.minFallDistance) return null;
        if (p.getMainHandItem().is(Items.MACE)) return null;

        Inventory inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).is(Items.MACE)) {
                int prev = inv.getSelectedSlot();
                inv.setSelectedSlot(i);
                return new Swap(mc, prev, -1, -1);
            }
        }
        if (!c.useInventory) return null;
        for (int i = 9; i < 36; i++) {
            if (inv.getItem(i).is(Items.MACE)) {
                int button = inv.getSelectedSlot();
                gm.handleInventoryMouseClick(p.inventoryMenu.containerId, i, button, ClickType.SWAP, p);
                return new Swap(mc, -1, i, button);
            }
        }
        return null;
    }

    public static void setPending(Swap s) { pending = s; }

    public static void flushPending() {
        if (pending != null) {
            Swap s = pending;
            pending = null;
            s.restore();
        }
    }
}
