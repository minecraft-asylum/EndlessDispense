# Listing text (Hangar, Modrinth)

Kept in step with README.md. Images: docs/images/ (also for the Modrinth gallery).

Title: **EndlessDispense**
Summary: Infinite dispensers and droppers for Paper: unlimited items for drop events, adventure maps and free-item stations.
Hangar: category Admin Tools; keywords `dispenser`, `dropper`, `infinite`, `unlimited`, `events`.
Modrinth: categories Utility, Game Mechanics, Adventure; loaders Paper, Purpur.

---

**Infinite dispensers and droppers that never run out.** Fill a dispenser or dropper, look at it and type `/supply`. It will dispense the same items forever. Ideal for drop events, free-item stations, adventure maps, parkour rewards, minigames and more.

![A row of dispensers made infinite with Endless Dispense](https://raw.githubusercontent.com/minecraft-asylum/EndlessDispense/refs/heads/master/docs/images/banner/banner-wide.png)

Unlike most infinite dispenser plugins, EndlessDispense keeps everything vanilla dispensers and droppers do:

- **Any item.** Custom names, enchantments, potions, player heads, items with custom data: what you put in comes out.
- **Every slot.** Different items in each slot, picked at random like vanilla.
- **Vanilla behaviour.** Arrows and fireworks are shot, TNT is primed, armour is equipped, buckets are emptied,
  shears shear.
- **Supports data packs.** Custom dispense behaviour through data packs keeps working (Minecraft 26.4).
- **Tools** and other unstackable items stay stocked.
- **Droppers** keep filling the container in front of them.

## Protected

While in endless mode, a block:

- cannot be opened
- cannot be fed or drained by hoppers, hopper minecarts or droppers
- survives explosions and withers
- can only be broken by players with `endlessdispense.destroy`, and drops nothing

## Usage

1. Fill the dispenser or dropper as you normally would.
2. Look at it and type `/supply`.
3. Power it with a button, a pressure plate or redstone.

![Right after /supply: the action bar says Dispenser is now Endless!](https://raw.githubusercontent.com/minecraft-asylum/EndlessDispense/master/docs/images/full/supply.png)

Type `/supply` again to turn endless mode off and edit the contents. `/supply on` and `/supply off` set it explicitly.

## Commands and permissions

| Command | Permission | |
|---|---|---|
| `/supply` | `endlessdispense.create` | Turns endless mode on or off for the block you are looking at |
| | `endlessdispense.destroy` | Allows breaking endless blocks |
| | `endlessdispense.update` | Informed about new versions |

All three default to operators. Only give the first two to players you trust: they allow unlimited item supplies.

The plugin can optionally check Modrinth for new versions and inform the console and operators. Set `update-check: false` in `config.yml` to disable.

Free and open source on [GitHub](https://github.com/minecraft-asylum/EndlessDispense). Bugs and ideas:
[issues](https://github.com/minecraft-asylum/EndlessDispense/issues).

Made for [Minecraft Asylum](https://minecraft-asylum.de/), a German survival server since 2012.
