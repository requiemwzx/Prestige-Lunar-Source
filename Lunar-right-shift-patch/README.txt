Prestige Lunar 1.20.1 - Right Shift GUI keybinding patch

Changes:
- Registers Right Shift (GLFW key 344) through Fabric KeyBindingHelper.
- Consumes the registered key press on client ticks and opens Prestige GUI when no screen is active.
- Keeps GLFW polling for the configurable Menu Key setting.
- Removes the previous world/player-only gate so the menu key listener can operate whenever Minecraft has a window.

Validation: modified source checks passed and ZIP was rebuilt from 292 stored entries. Build and live Lunar test still required.