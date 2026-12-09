### Minecraft 1.21.1

- Ported Jujutsu Kaisen to Minecraft 1.21.1 and NeoForge.
- Migrated combat hooks, entity tracking, rendering, and datapack resources to the 1.21.1 APIs.
- Fixed Inventory Curse storage and imbuement updates so copied stacks retain independent data.
- Fixed curse spawning in pyramids and item-frame placement in JJK structures.
- Fixed temporary domain and veil blocks dropping container contents during replacement or losing the original block across repeated saves.
- Fixed pointer selection in the ability, domain, and melee radial menus.
- Added inventory and held-item models for Gun, Arm Blade, Wings, Horse Legs, and Instant Spirit Body of Distorted Killing using their existing wearable meshes.
- Changed the default JJK menu key to J to avoid the multiplayer Social Interactions shortcut.

### Minecraft 1.20.6

- Playful Cloud's damage is now to the power of 1.25
- Finished porting to 1.20.6
- Domain rework (not finished)
  - Domains no longer use blocks for an illusion but instead transfer to a temporary dimension
  - In domain clashes the skybox are split between the clashing domains
  - Added entity handling inside domain dimension
  - Added floors to domains (WIP)
- Improved lightning visuals
- Improved Hollow Purple visuals
- Improved Pure Love visuals
- Nerfed Output RCT
- Slicing entities with dismantle
- GeckoLib model support for dismantle
- Bug fixing
- Ragdoll physics for entity slicing
- Made curse manipulation curses get released upon death
