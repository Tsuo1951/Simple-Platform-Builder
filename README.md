Simple Platform Builder is a Minecraft Forge mod that automates the repetitive task of building flat platforms. Whether you are expanding a factory, preparing a skyblock island or laying the foundation for a new base, simply supply the blocks, configure the dimensions and let the Builder do the work.

No energy. No additional mod dependencies. Just building materials.

## Features

| Feature | Description |
| :--- | :--- |
| Custom dimensions | Configure each platform from 1 × 1 to 256 × 256 blocks. |
| Floor & border | Select independent materials for the floor and optional perimeter. |
| Repeat XZ | Create up to 16 × 16 connected platforms without gaps. |
| Material Counter | Check available stock, estimated remaining requirements and shortages. |
| Fast construction | Place up to 50 blocks per tick per Builder. |
| Inventory integration | Automatically consume materials from adjacent inventories. |
| Build controls | Start, pause, resume or reset construction. |
| Persistent progress | Continue unfinished construction after saving and reloading the world. |
| Existing blocks | Skip occupied positions instead of replacing them. |

## Getting Started

1. Place the **Platform Builder** one block above the intended floor level.
2. Attach a chest or compatible inventory containing your building materials.
3. Right-click the Builder and configure the X and Z dimensions.
4. Select a floor material and, optionally, a different border material.
5. Configure repetitions in the **Repeat** tab and check materials in the **Stock** tab.
6. Press **Build**.

The first platform is centered around the Builder at Y − 1. If materials run out, replenish the adjacent inventory and construction will resume automatically.

## Repeat XZ

Build connected sections instead of configuring every platform individually. Each copy retains its own border, allowing you to create organized factory grids.

| Configuration | Example |
| :--- | ---: |
| Individual platform | 11 × 11 |
| Repeat X | 2 |
| Repeat Z | 3 |
| Total platforms | 6 |
| Combined area | 22 × 33 |
| Total block positions | 726 |

Repeat counts include the original platform. Construction is horizontal only.

## Material Counter

The Stock tab displays available materials, estimated remaining requirements and shortages for the selected floor and border. When both use the same material, their requirements are combined.

Stock is refreshed every 10 ticks while the menu is open. Requirements assume that unprocessed positions are empty, so actual consumption may be lower.

## Performance & Construction Behavior

- Up to **50 placements per tick**, equivalent to 1,000 blocks per second at 20 TPS under ideal conditions.
- Construction is processed incrementally rather than placing an entire platform in one tick.
- The Builder waits for missing materials, unloaded chunks or obstructing entities.
- Resetting progress does not remove previously placed blocks.

## Compatibility

Adjacent inventories are accessed through Forge's `IItemHandler` capability. Vanilla chests and compatible modded storage can supply building materials. Only supported full blocks are accepted.

Third-party storage compatibility depends on its exposed item handler. Direct AE2 ME network access is not implemented; an export bus can supply an adjacent inventory instead.

On protected multiplayer servers, verify compatibility with claim and protection mods before use.

## Installation

## Requirements: Minecraft Java Edition 1.20.1, Forge 47.x and Java 17.

Place the mod JAR in the `mods` folder of your Forge instance. For multiplayer, install it on both the server and clients.

## License

All Rights Reserved.

Develop by Tsuo1951
