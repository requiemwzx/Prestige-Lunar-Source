package dev.zprestige.prestige.client;

import dev.zprestige.prestige.client.handler.impl.KeybindHanlder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Opens the Prestige ClickGUI using Fabric's keybinding event and a GLFW
 * polling fallback for a configurable menu key.
 */
public final class PrestigeClient implements ClientModInitializer {
    private boolean wasKeyDown;
    private KeyBinding rightShiftKey;

    @Override
    public void onInitializeClient() {
        rightShiftKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.prestige.open_gui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.prestige"
        ));

        System.out.println("[Prestige] Client GUI key fallback initialized (Right Shift / key 344).");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) {
                wasKeyDown = false;
                return;
            }

            Object configuredBind = Prestige.Companion.getModuleManager().getMenu().getBind().getObject();
            int keyCode = configuredBind instanceof Number
                ? ((Number) configuredBind).intValue()
                : GLFW.GLFW_KEY_RIGHT_SHIFT;

            // Consume Fabric's queued key press every tick. It is used for the
            // default Right Shift bind; the polling path still supports custom binds.
            boolean registeredRightShiftPress = rightShiftKey.wasPressed();
            boolean configuredKeyDown = keyCode >= 0
                && keyCode <= GLFW.GLFW_KEY_LAST
                && GLFW.glfwGetKey(client.getWindow().getHandle(), keyCode) == GLFW.GLFW_PRESS;

            boolean pressed = (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT && registeredRightShiftPress)
                || (configuredKeyDown && !wasKeyDown);

            if (pressed && client.currentScreen == null) {
                KeybindHanlder.setScale(client.getWindow().getScaleFactor());
                Prestige.Companion.getClickGUI().setInitPos(true);
                client.getWindow().setScaleFactor(2.0);
                client.setScreen(Prestige.Companion.getClickGUI());
                System.out.println("[Prestige] ClickGUI opened by Right Shift/Fabric keybinding (key=" + keyCode + ").");
            }

            wasKeyDown = configuredKeyDown;
        });
    }
}
