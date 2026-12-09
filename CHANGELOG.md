* Add a NbtCompound data field to FluidStack
* Remove leftover debug prints in ButtonBlockTemplate
* FenceGateBlockTemplate now opens away from the player
* Fix the textures being stretched on the WallBlockTemplate
* Fix broken collision on the PaneBlockTemplate
* Complete rewrite of the Block Template module
  * Mods can now register their own ModelTemplate using ModelTemplateRegistryEvent
  * These templates can generate block models and blockstates