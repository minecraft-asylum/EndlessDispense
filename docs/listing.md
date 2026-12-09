# Listing text (Hangar, Modrinth)

Kept in step with README.md.

Title: **EndlessDispense**
Summary: Infinite dispensers and droppers: fill them, type /supply, done. Every vanilla dispenser behaviour kept.

---

EndlessDispense lets server owners and moderators create dispensers and droppers that never run out of stock. Useful
for drop events, free-item stations, adventure maps and minigames.

Unlike most plugins of its kind, it keeps everything vanilla dispensers and droppers do:

- **Any item**, including items with custom names, enchantments, components or data.
- **Different items in each slot**, picked at random like vanilla.
- **Special dispense behaviour**: arrows and fireworks are shot, TNT is primed, armour is equipped, buckets are emptied,
  shears shear.
- **Droppers** keep filling the container in front of them.

## Usage

1. Fill the dispenser or dropper as you normally would.
2. Look at it and type `/supply`.

That's it: activate it with a button, a plate or redstone. Type `/supply` again to turn endless mode off.

While in endless mode, the block cannot be opened, hoppers cannot move items into or out of it, and explosions leave it
standing. Only players with `endlessdispense.destroy` can break it, and its contents are not dropped.

## Commands and permissions

| Command | Permission | |
|---|---|---|
| `/supply` | `endlessdispense.create` | Toggles endless mode for the block you are looking at (`/supply on`, `/supply off`) |
| | `endlessdispense.destroy` | Allows breaking endless blocks |

Both default to operators. Only give them to players you trust: they allow infinite item supplies.

## Requirements

Paper 1.21 or newer (Purpur works too), Java 21. Messages can be changed in `plugins/EndlessDispense/messages.yml`
(MiniMessage or `&` colour codes).

Source and issues: https://github.com/minecraft-asylum/EndlessDispense
