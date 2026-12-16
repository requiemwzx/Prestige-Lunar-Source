Prestige Lunar 1.20.1 - Right Control GUI key patch

Changes:
- Default Menu Key changed from Right Shift (344) to Right Control (345).
- Registers Right Control through Fabric KeyBindingHelper.
- Migrates a legacy saved default value of 344 to 345 at client initialization.
- Keeps GLFW polling for a user-configured alternate key.

Validation: ZIP was rebuilt from the source archive and modified files were inspected. Gradle and in-game testing remain required.