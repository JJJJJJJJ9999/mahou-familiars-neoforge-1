# Mahou Tsukai: Familiars

An addon for **Mahou Tsukai** (stepsword), with two separate projects:

| Folder | Loader | Minecraft | Java |
|---|---|---|---|
| `forge-1.20.1/` | Forge 47.x (ForgeGradle 6) | 1.20.1 | 17 |
| `neoforge-1.21.1/` | NeoForge 21.1.x (ModDevGradle 2) | 1.21.1 | 21 |

Both projects have the same gameplay. They differ only in loader-specific code: networking, events, saved data, GUI rendering and the toml/recipe formats.

## Building

```
cd forge-1.20.1      # or neoforge-1.21.1
./gradlew build      # gradlew.bat build on Windows
```
The jar is written to `build/libs/`. Put it in `mods/` along with Mahou Tsukai for the same loader and Minecraft version.

The addon does **not** need Mahou Tsukai to compile, because it reads mahou by reflection. To test with `./gradlew runClient`, drop the Mahou Tsukai jar into `run/mods/`, or uncomment the `curse.maven` line in `build.gradle`.

## Gameplay

### Familiarise scroll
* Crafting: shapeless recipe of **paper + lead + amethyst shard + redstone**. You can change it in `data/mahou_familiars/recipe(s)/familiarise_scroll.json`. It is also in the Tools & Utilities creative tab.
* Hold the scroll and **right-click a creature**:
  * If you are not aiming at a creature, nothing happens and the scroll is **not** used up.
  * If your familiar inventory is full, the creature is **not** familiarised and the scroll is **not** used up. A message tells you why.
  * Otherwise the scroll is consumed and the creature is tagged as familiarised for you. Bound creatures don't despawn.
* When a familiarised creature **dies from any cause** (you, another player, lava, anything else), a parchment of it goes into **your** familiar inventory. This works even if you are offline at the time.
* Players, the Ender Dragon, the Wither and anything in the `bosses` entity tag can't be familiarised.
* A creature that is bound but still alive reserves a slot. It shows as `...` in the inventory, so you can't overfill the inventory by binding many creatures before they die.

### Familiar inventory (default key **G**)
* Starts at **6 slots**. You get **+1 slot for every 3000 maximum mahou**, up to **15**. Slots you haven't unlocked yet are shown greyed out.
* **Left-click a parchment** to open that familiar's control panel. A green dot means the familiar is on the field.
* The **Movement** and **Attack Logic** buttons open sub-buttons that apply to **every familiar currently on the field**:
  * Movement: `Call Back`, `Follow`, `Stay`, `Back`
  * Attack Logic: `Neutral`, `Defensive`, `Aggressive`, `Back`

### Control panel (one familiar)
* **Summon / Dismiss**: brings the familiar out of its parchment at full health, or sends it back.
* **Movement**
  * `Call Back`: teleports the familiar to a safe spot next to you right away. This also works across dimensions and from unloaded chunks.
  * `Follow`: the familiar walks to you along normal pathfinding, which avoids lava, fire and drops. If it falls more than 32 blocks behind, it teleports to a safe spot beside you.
  * `Stay`: the familiar stays where it is. It still hits anything that comes within reach, and ranged mobs still shoot.
  * `Back`
* **Attack Logic**
  * `Neutral`: attacks only what you signal. Look at an entity and press the **signal key (default V)**.
  * `Defensive`: attacks only entities that have attacked you (it remembers them for 60 seconds).
  * `Aggressive`: attacks every **hostile** mob within 16 blocks, and anything that attacks you.
  * `Back`
* **Familiar Magic**
  * `Exchange`: you and the familiar swap places.
  * `Experience`: you take remote control of the familiar. The camera moves into it, WASD/space/shift move it, the mouse aims and left-click attacks. Your body stays where it is. Press the **exit key (default B)** to return.
  * `Back`
* **Release**: deletes the parchment permanently to free the slot. You have to click it twice to confirm.
* **Back to Familiars**: returns to the familiar inventory.

### Keybinds
All three can be changed under *Options → Controls → Key Binds → Mahou Tsukai: Familiars*.

| Action | Default |
|---|---|
| Open familiar inventory | G |
| Signal attack (for Neutral familiars) | V |
| Exit Experience | B |

### Other behaviour
* Familiars never target their owner or the owner's other familiars. Hostile mobs lose their normal targeting when summoned, so a summoned zombie won't hunt players.
* By default, summoned familiars drop **no loot or XP** when they die, so you can't farm them by resummoning. If a summoned familiar dies, its parchment stays in your inventory and you can summon it again.
* If you change dimension, familiars set to Follow come with you. Familiars set to Follow that were left behind in unloaded chunks catch up automatically.

## Config (`serverconfig/mahou_familiars-server.toml`)
`baseSlots` (6), `maxSlots` (15), `mahouPerSlot` (3000), `experienceRange` (64), `followTeleportDistance` (32), `summonsDropLoot` (false).

## Notes and limitations
* **Mahou hook:** slot growth calls `stepsword.mahoutsukai.util.Utils.getPlayerMahou(player).getMaxMana()` by reflection. If Mahou Tsukai renames this, the game logs a warning and everyone stays at the base 6 slots. Nothing crashes. The fix goes in `compat/MahouCompat.java`.
* **Slot growth uses *maximum* mahou**, which is the amount that increases as you level up.
* Mobs that use the newer "brain" AI (villagers, piglins, hoglins, axolotls, goats, frogs, allays, the warden) don't fully follow Follow/Stay/attack orders, because their brain overrides normal goals. They still never target you.
* Mobs with unusual attacks that aren't standard ranged mobs (blazes, ghasts) melee instead of using their special attack. Skeletons, witches, snow golems and drowned do use ranged attacks.
* Experience works within `experienceRange` blocks and stops if the familiar leaves your loaded area, dies, or is dismissed. Possessing a creeper, spider or enderman gives you their vanilla view shader.
