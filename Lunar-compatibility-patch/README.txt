Prestige Lunar 1.20.1 compatibility patch

Change:
- Removed the custom overwrite of GameRenderer.updateTargetedEntity(float).
- This leaves Minecraft's vanilla method body intact so Lunar's mixin can target it.
- Removed the associated custom ReachEvent-based targeting override and obsolete imports/fields.
- Kept render3dHook, renderWorld, adjustFloatingTimeLeft, loadAllTheShaders, and tiltViewWhenHurt.

Build/test status: source/archive checks passed. Gradle compilation and in-game Lunar test are still required.