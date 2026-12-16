package dev.zprestige.prestige.client;

import dev.zprestige.prestige.client.handler.impl.KeybindHanlder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Opens the Prestige ClickGUI with Right Control, using Fabric's registered
 * keybinding and GLFW polling as a fallback.
 */
public final class PrestigeClient implements ClientModInitializer {
    private static final int DEFAULT_GUI_KEY = GLFW.GLFW_KEY_RIGHT_CONTROL;
    private static final int PREVIOUS_DEFAULT_GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private boolean wasKeyDown;
    private KeyBinding rightControlKey;

    @Override
    public void onInitializeClient() {
        // Migrate the old built-in Right Shift key to Right Control.
        // This prevents a saved legacy value from overriding the new default.
        Object oldBind = Prestige.Companion.getModuleManager().getMenu().getBind().getObject();
        if (!(oldBind instanceof Number)
            || ((Number) oldBind).intValue() == PREVIOUS_DEFAULT_GUI_KEY) {
            Prestige.Companion.getModuleManager().getMenu().getBind().invokeValue(DEFAULT_GUI_KEY);
        }

        rightControlKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.prestige.open_gui",
            InputUtil.Type.KEYSYM,
            DEFAULT_GUI_KEY,
            "category.prestige"
        ));

        System.out.println("[Prestige] GUI key initialized (Right Control / key 345).");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) {
                wasKeyDown = false;
                return;
            }

            Object configuredBind = Prestige.Companion.getModuleManager().getMenu().getBind().getObject();
            int keyCode = configuredBind instanceof Number
                ? ((Number) configuredBind).intValue()
                : DEFAULT_GUI_KEY;

            // Fabric's keybinding queue handles Right Control; GLFW polling
            // keeps the Prestige Menu Key setting usable for other key choices.
            boolean registeredRightControlPress = rightControlKey.wasPressed();
            boolean configuredKeyDown = keyCode >= 0
                && keyCode <= GLFW.GLFW_KEY_LAST
                && GLFW.glfwGetKey(client.getWindow().getHandle(), keyCode) == GLFW.GLFW_PRESS;

            boolean pressed = registeredRightControlPress || (configuredKeyDown && !wasKeyDown);

            if (pressed && client.currentScreen == null) {
                KeybindHanlder.setScale(client.getWindow().getScaleFactor());
                Prestige.Companion.getClickGUI().setInitPos(true);
                client.getWindow().setScaleFactor(2.0);
                client.setScreen(Prestige.Companion.getClickGUI());
                System.out.println("[Prestige] ClickGUI open requested (Right Control / configured key=" + keyCode + ").");
            }

            wasKeyDown = configuredKeyDown;
        });
    }
}
