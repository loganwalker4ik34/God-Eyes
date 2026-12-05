package dev.plumajb.godeye;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public final class GodEyeClient implements ClientModInitializer {
    private boolean menuKeyWasDown;
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        Config.load();
        System.out.println("[godeye] loaded, menu: Right Shift, Insert or /godeye");

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("godeye").executes(ctx -> {
                    openRequested = true;
                    return 1;
                })));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (client.player != null) {
                client.gui.getChat().addMessage(Component.literal("[God-Eye] loaded. Menu: Right Shift, Insert or /godeye"));
            }
        }));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (level.isClientSide() && player == mc.player && entity instanceof LivingEntity) {
                MaceSwitcher.Swap s = MaceSwitcher.begin(mc);
                if (s != null) MaceSwitcher.setPending(s);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.START_CLIENT_TICK.register(SuperBow::tick);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            pollMenu(mc);
            MaceSwitcher.flushPending();
            KillAura.tick(mc);
            Speed.tick(mc);
            Esp.tick(mc);
        });
    }

    private void pollMenu(Minecraft mc) {
        long window = GLFW.glfwGetCurrentContext();
        boolean down = window != 0L
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_INSERT) == GLFW.GLFW_PRESS);
        boolean pressed = down && !menuKeyWasDown;
        menuKeyWasDown = down;

        if (pressed) openRequested = true;
        if (openRequested && mc.screen == null && mc.player != null) {
            openRequested = false;
            mc.setScreen(new ConfigScreen(null));
        }
    }
}
