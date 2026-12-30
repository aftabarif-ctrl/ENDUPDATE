# Void Guillotine (Fabric, Minecraft 26.3)

## Build the .jar (renaming the zip does NOT work: Java code must be compiled)
1. Install JDK 25.
2. Unzip, open a terminal in this folder.
3. Windows: `gradlew.bat build`   macOS/Linux: `./gradlew build`
4. The mod is `build/libs/voidguillotine-1.1.0.jar`.

No JDK? Upload the folder contents (including `.github`) to a new GitHub repository,
open Actions > build, and download the `voidguillotine-jar` artifact.

## Install
Install Fabric Loader 0.20.1+ for 26.3, then put the jar and Fabric API (26.3) in `mods`.

## Play
- Get it: defeat The Void Executioner (or Combat creative tab / `/give`).
- Craft the Void Sigil: corners crying obsidian, edges eyes of ender, centre diamond.
- Use the Sigil in the End to summon the boss (400 health; melee with wither, Void Slam,
  Crescent Cleave, Blink). It gets faster below half health and always drops the weapon.
- Enchantment: Event Horizon I-III (enchanting table or `/enchant @s voidguillotine:event_horizon 3`).
  At the end of its flight the blade hovers, pulls enemies within 3/4/5 blocks, then implodes
  for 4/8/12 damage.
- Attack: throw the blade (14 damage per pass, 8 blocks, bypasses shields, pins large mobs).
- Use: Overload for 6 s (16 blocks, faster), then a 10 s cooldown.

## Status
Not compiled or play-tested by the author. If the build reports errors, send the full log back.
