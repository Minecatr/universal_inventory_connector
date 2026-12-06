# Universal Inventory Connector (NeoForge 1.21.1)

Fork of [ledokua/ae2_inventory_connector](https://github.com/ledokua/ae2_inventory_connector) (MIT) that no longer
depends on Applied Energistics 2.

The **Inventory Connector** finds chests and other inventories around it (through inventories and Tom's trims,
range 16) and exposes them as **one combined inventory** on all six faces. Anything that can attach to a chest
can attach to it:

- **Refined Storage 2**: put an *External Storage* against the connector.
- **AE2**: put a *Storage Bus* against it.
- Tom's Simple Storage, hoppers, pipes, other mods' importers/exporters: same idea.

No cables, channels or power are needed on the connector itself, and it never ticks.

## How it stays cheap

Unchanged from the original: inventories are rescanned only after a watched block changes or a chunk loads/unloads,
and a `BlockEntity#setChanged` hook marks just the changed inventory for a single re-read the next time something
asks. Item totals are cached.

## The virtual inventory

Slots are virtual and compact: a type with 150 items and max stack 64 shows up as three slots (64, 64, 22), followed by
one always-empty slot. No slot holds more than a normal stack, so mods that follow the vanilla item handler contract
behave correctly. Inserted items go wherever there is room in the connected inventories; slot indices only identify
which item to extract.

## Choosing what connects

- `universal_inventory_connector:trims` (block tag): blocks the scan passes through. Includes Tom's trims.
- `universal_inventory_connector:connector_skip` (block tag): never used as inventories.
- `connectorBlacklist` (config): same as the skip tag without a datapack. Default: `["@refinedstorage", "@ae2"]`.
  Keep storage network devices listed: they expose a whole network through their item handler and would be
  counted twice (or create a loop).

## Config: `serverconfig/universal_inventory_connector-server.toml`

| Key | Default | Meaning |
|---|---|---|
| `scanRange` | 16 | max distance of discovered inventories |
| `maxScannedBlocks` | 8192 | hard cap on blocks visited per scan |
| `onlyTrimsConnect` | false | scan continues only through trims |
| `safetyRefreshTicks` | 200 | every N ticks, flag all inventories for a lazy re-read; 0 = off |
| `connectorBlacklist` | `["@refinedstorage", "@ae2"]` | blocks/tags/mods never used as inventories |

## Build

`./gradlew build` produces `build/libs/universal_inventory_connector-1.21.1-<version>.jar`. Install on server and clients.
