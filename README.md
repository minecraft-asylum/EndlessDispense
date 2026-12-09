# EndlessDispense

A [Paper](https://papermc.io/) plugin for infinite dispensers and droppers. Requires Paper 1.21 or newer and Java 21.

EndlessDispense allows server owners and moderators to create dispensers and droppers which never run out of stock. This
is especially useful for drop events, distributing free items, adventures, etc.

In contrast to many other plugins of its kind, the plugin preserves all vanilla functions of droppers and dispensers,
including:

* Support for all items, including those with special tags, properties, or custom nbt data
* Different items for each slot
* Special dispense behavior, e.g., the shooting of projectiles

[![Endless dispensers on a dock firing rockets at sunset](docs/images/small/fireworks.jpg)](docs/images/full/fireworks.png)

Developed for and used on [Minecraft Asylum](https://minecraft-asylum.de/), a German survival server since 2012.

## Usage

Setting up dispensers with infinite supply is easy.

1. Fill the dispenser or dropper as you would normally.
2. Look at the block and type `/supply` (or `/supply on`).

That's it. You can now activate the dispenser with normal means, e.g., a button. While in endless mode, the block
cannot be opened, hoppers, hopper minecarts and droppers cannot move items into or out of it, and explosions and
withers leave it standing. Only players with `endlessdispense.destroy` can break it; its contents are not dropped.

To disable the endless mode, look at the block and type `/supply` again (or `/supply off`).

## Commands & Permissions

| Command       | Description                                             | Permission               |
|---------------|---------------------------------------------------------|--------------------------|
| `/supply`     | Toggles endless mode for the block you are looking at.  | `endlessdispense.create` |
| `/supply on`  | Enables endless mode for the block you are looking at.  | `endlessdispense.create` |
| `/supply off` | Disables endless mode for the block you are looking at. | `endlessdispense.create` |

* **`endlessdispense.create`**: Allows creating and toggling endless dispensers.
* **`endlessdispense.destroy`**: Allows breaking endless dispensers.
* **`endlessdispense.update`**: Told on join when a new version is out.

All three default to operators.

## Update Check

The plugin asks Modrinth for new versions at startup and every 12 hours, and tells the console and players with
`endlessdispense.update` when one is out for the server's Minecraft version. It downloads nothing and sends nothing
about the server. Turn it off with `update-check: false` in `plugins/EndlessDispense/config.yml`.

## For Developers

Contributions are welcome and encouraged.

* `./gradlew build` builds `build/libs/EndlessDispense-<version>.jar` and runs the unit tests.
* `scripts/ittest/run --lane paper-min|paper-max|paper-canary` starts a real Paper server with the plugin and a probe
  plugin (`src/ittest`) that builds each case (hoppers, droppers, explosions, unstackable items) and checks it. CI runs
  the oldest and newest supported Paper on every push, and the newest stable Paper nightly.

The version comes from the latest `v*` tag: `v2.0.0` builds as `2.0.0`, later commits as `2.0.1-dev.<n>+<hash>`.

### Releasing

1. Tag the commit on `master`, e.g. `git tag v2.0.1 && git push origin v2.0.1`.
2. CI builds it and creates a draft GitHub release with the jar and generated notes. Edit the notes.
3. Publishing the release uploads the same jar to Hangar and Modrinth (`HANGAR_API_TOKEN`, `MODRINTH_API_TOKEN`).
   A tag with a suffix (`v2.1.0-beta.1`) becomes a prerelease and is not published to the listings.

## Feature Requests and Bugs

Please create an issue to report any problems or request new features.
