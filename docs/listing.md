# Listing text (Hangar, Modrinth)

Kept in step with README.md.

Title: **EndlessDispense**
Summary: Infinite dispensers and droppers for Paper: unlimited items for drop events, adventure maps and free-item stations.
Hangar: category Admin Tools; keywords `dispenser`, `dropper`, `infinite`, `unlimited`, `events`.
Modrinth: categories Utility, Game Mechanics, Adventure; loaders Paper, Purpur.

---

**Infinite dispensers and droppers that never run out.** Fill a dispenser or dropper as usual, look at it and type
`/supply`. From then on it hands out the same items forever: for drop events, free-item stations, adventure maps,
parkour rewards or minigames.

<!-- Hero image: docs/images/ -->

Unlike most infinite dispenser plugins, EndlessDispense keeps everything vanilla dispensers and droppers do:

- **Any item.** Custom names, enchantments, potions, player heads, items with custom data: what you put in comes out.
- **Every slot.** Different items in each slot, picked at random like vanilla.
- **Vanilla behaviour.** Arrows and fireworks are shot, TNT is primed, armour is equipped, buckets are emptied,
  shears shear.
- **Tools and other unstackable items** stay stocked too.
- **Droppers** keep filling the container in front of them.

## Protected

While in endless mode, a block:

- cannot be opened,
- cannot be fed or drained by hoppers or droppers,
- survives explosions,
- can only be broken by players with `endlessdispense.destroy`, and drops nothing.

Players get what you put in, and nothing else.

## Usage

1. Fill the dispenser or dropper as you normally would.
2. Look at it and type `/supply`.
3. Power it with a button, a pressure plate or redstone.

Type `/supply` again to turn endless mode off and edit the contents. `/supply on` and `/supply off` set it explicitly.

## Commands and permissions

| Command | Permission | |
|---|---|---|
| `/supply` | `endlessdispense.create` | Turns endless mode on or off for the block you are looking at |
| | `endlessdispense.destroy` | Allows breaking endless blocks |

Both default to operators. Only give them to players you trust: they allow unlimited item supplies.

## Requirements

- Paper 1.21 or newer, or a fork such as Purpur. Java 21. Not for Spigot or CraftBukkit.
- No other plugins needed. Messages can be changed in `plugins/EndlessDispense/messages.yml` (MiniMessage or `&`
  colour codes).

Free and open source on [GitHub](https://github.com/minecraft-asylum/EndlessDispense). Bugs and ideas:
[issues](https://github.com/minecraft-asylum/EndlessDispense/issues).

Made for [Minecraft Asylum](https://minecraft-asylum.de/), a German survival server since 2012.
