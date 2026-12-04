# Silent Client (Fabric) - Minecraft Java 1.21.11 and 26.2

Open the menu with RIGHT SHIFT - in game AND on the title screen, world list, server list and pause menu.
Every module also gets an optional toggle key in Options > Controls (Miscellaneous), unbound by default.
Macro keys: "Silent Macro 1-8" in the same place.

## Get the .jar
1. Create a GitHub repository and upload ALL files (keep the .github folder).
2. Actions tab -> "Build Silent Client" -> Run workflow.
3. Download artifacts "silent-1.21.11" / "silent-26.2" (zip containing the jar).
4. Put the jar in .minecraft/mods with Fabric Loader + Fabric API.

Local build: JDK 21 (1.21.11) or JDK 25 (26.2), Gradle 9.2.1+/9.5.1+, then `gradle build` inside silent-1.21.11 or silent-26.2.

## Modules (32)
Tracking: Chest Tracker, Container Tooltip, Monster Closet, NBT Viewer
HUD (all draggable in "HUD Editor", each has scale/background/color): Watermark, FPS, Ping, Coordinates, Keystrokes,
  Target HUD, Armor HUD, Effect Time, Shield Status, Health Indicator, Minimap
Visual: Dark GUI, Fullbright, Performance, Freecam (experimental), Zoom
Utility: Auto Switch, Auto Drop, Crafter Presets, Inventory Tools (sort/steal/store), Mouse Tweaks (lite), Tweaks, Macros, Auto Sprint
Misc: Name Protect, Chat Patches (+Chat Log screen), Death Point, Durability Alert
Menu buttons: HUD Editor, Accounts (offline name switcher + premium check), Chat Log (searchable, click a line to copy)

Config: .minecraft/config/silentclient/
