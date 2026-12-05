package dev.plumajb.godeye;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public final class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("God-Eye"));
        this.parent = parent;
    }

    private static final class ValueSlider extends AbstractSliderButton {
        private final String label;
        private final double min, max;
        private final String fmt;
        private final DoubleConsumer setter;

        ValueSlider(int x, int y, int w, String label, double min, double max, String fmt,
                    DoubleSupplier getter, DoubleConsumer setter) {
            super(x, y, w, 20, Component.empty(), (getter.getAsDouble() - min) / (max - min));
            this.label = label; this.min = min; this.max = max; this.fmt = fmt; this.setter = setter;
            updateMessage();
        }

        @Override protected void updateMessage() {
            if (label == null) return;
            setMessage(Component.literal(label + ": " + String.format(fmt, min + value * (max - min))));
        }

        @Override protected void applyValue() { setter.accept(min + value * (max - min)); }
    }

    private Button toggle(int x, int y, int w, String label, BooleanSupplier get, Runnable flip) {
        return Button.builder(text(label, get.getAsBoolean()), b -> {
            flip.run();
            b.setMessage(text(label, get.getAsBoolean()));
        }).bounds(x, y, w, 20).build();
    }

    private static Component text(String label, boolean on) {
        return Component.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private static int page = 0;

    private static final String[] PAGES = { "Combat", "Movement", "Visual / Bow" };

    @Override
    protected void init() {
        Config c = Config.get();
        int w = 150, gap = 4, left = this.width / 2 - w - gap / 2, right = this.width / 2 + gap / 2;
        int y0 = Math.max(6, this.height / 2 - 112), row = 24;

        int tabW = 100, tabX = this.width / 2 - (tabW * 3 + gap * 2) / 2;
        for (int i = 0; i < PAGES.length; i++) {
            final int idx = i;
            Button b = Button.builder(Component.literal((i == page ? "> " : "") + PAGES[i]), x -> { page = idx; rebuildWidgets(); })
                    .bounds(tabX + i * (tabW + gap), y0, tabW, 20).build();
            addRenderableWidget(b);
        }
        int top = y0 + 28;

        if (page == 0) {
            int y = top;
            addRenderableWidget(toggle(left, y, w, "KillAura", () -> c.killAura, () -> c.killAura = !c.killAura)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Range", 1.0, 6.0, "%.1f", () -> c.range, v -> c.range = v)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "FOV", 10, 360, "%.0f", () -> c.fov, v -> c.fov = v)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Cooldown", 0.0, 1.0, "%.2f", () -> c.cooldownThreshold, v -> c.cooldownThreshold = v)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Turn speed", 0.05, 1.0, "%.2f", () -> c.rotationSpeed, v -> c.rotationSpeed = v)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Max turn/tick", 1, 180, "%.0f", () -> c.maxTurnPerTick, v -> c.maxTurnPerTick = v)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Attack angle", 1, 90, "%.0f", () -> c.attackAngle, v -> c.attackAngle = v)); y += row;
            addRenderableWidget(Button.builder(prio(c), b -> { c.priority = (c.priority + 1) % 2; b.setMessage(prio(c)); })
                    .bounds(left, y, w, 20).build());

            y = top;
            addRenderableWidget(toggle(right, y, w, "Players", () -> c.targetPlayers, () -> c.targetPlayers = !c.targetPlayers)); y += row;
            addRenderableWidget(toggle(right, y, w, "Hostile", () -> c.targetHostile, () -> c.targetHostile = !c.targetHostile)); y += row;
            addRenderableWidget(toggle(right, y, w, "Passive", () -> c.targetPassive, () -> c.targetPassive = !c.targetPassive)); y += row;
            addRenderableWidget(toggle(right, y, w, "Invisible", () -> c.targetInvisible, () -> c.targetInvisible = !c.targetInvisible)); y += row;
            addRenderableWidget(toggle(right, y, w, "Through walls", () -> c.throughWalls, () -> c.throughWalls = !c.throughWalls)); y += row;
            addRenderableWidget(toggle(right, y, w, "AutoMace", () -> c.autoMace, () -> c.autoMace = !c.autoMace)); y += row;
            addRenderableWidget(new ValueSlider(right, y, w, "Min fall", 0.0, 50.0, "%.1f", () -> c.minFallDistance, v -> c.minFallDistance = v)); y += row;
            addRenderableWidget(toggle(right, y, w, "Mace from inv.", () -> c.useInventory, () -> c.useInventory = !c.useInventory));
        } else if (page == 1) {
            int y = top;
            addRenderableWidget(toggle(left, y, w, "Speed", () -> c.speedEnabled, () -> c.speedEnabled = !c.speedEnabled)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "Speed (b/tick)", 0.05, 1.5, "%.2f", () -> c.speedValue, v -> c.speedValue = v)); y += row;
            addRenderableWidget(toggle(left, y, w, "Speed in air", () -> c.speedInAir, () -> c.speedInAir = !c.speedInAir));
            addRenderableWidget(toggle(right, top, w, "Strafe (air control)", () -> c.strafeEnabled, () -> c.strafeEnabled = !c.strafeEnabled));
        } else {
            int y = top;
            addRenderableWidget(toggle(left, y, w, "ESP", () -> c.espEnabled, () -> c.espEnabled = !c.espEnabled)); y += row;
            addRenderableWidget(new ValueSlider(left, y, w, "ESP range", 8, 128, "%.0f", () -> c.espRange, v -> c.espRange = v)); y += row;
            addRenderableWidget(toggle(left, y, w, "ESP players", () -> c.espPlayers, () -> c.espPlayers = !c.espPlayers)); y += row;
            addRenderableWidget(toggle(left, y, w, "ESP hostile", () -> c.espHostile, () -> c.espHostile = !c.espHostile)); y += row;
            addRenderableWidget(toggle(left, y, w, "ESP passive", () -> c.espPassive, () -> c.espPassive = !c.espPassive));

            y = top;
            addRenderableWidget(toggle(right, y, w, "Super bow", () -> c.superBow, () -> c.superBow = !c.superBow)); y += row;
            addRenderableWidget(new ValueSlider(right, y, w, "Multiplier", 1.0, 10.0, "%.1f", () -> c.superBowMultiplier, v -> c.superBowMultiplier = v)); y += row;
            addRenderableWidget(new ValueSlider(right, y, w, "Packets/step", 1, 50, "%.0f", () -> c.superBowPacketsPerStep, v -> c.superBowPacketsPerStep = (int) Math.round(v))); y += row;
            addRenderableWidget(toggle(right, y, w, "Full draw only", () -> c.superBowFullDrawOnly, () -> c.superBowFullDrawOnly = !c.superBowFullDrawOnly));
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(this.width / 2 - 50, top + row * 8 + 8, 100, 20).build());
    }

    private static Component prio(Config c) {
        return Component.literal("Priority: " + (c.priority == 0 ? "Closest" : "Lowest health"));
    }

    @Override
    public void onClose() {
        Config.save();
        Minecraft.getInstance().setScreen(parent);
    }
}
