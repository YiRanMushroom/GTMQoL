+++
title = "GTMQoLMultiblocks: registration and recipes of SAF, DTFR, ILCR, void miner, fishing pond, behind machines.* toggles"
keys = [ "addcyclicmachinelang", "machines config", "magical assembler recipe", "multiblock base" ]
updated = "2026-12-21 14:30:00"
checked = "2026-11-12"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/common/multiblock/GTMQoLMultiblocks.java"
snippet = "public static void init() {\n        GTMQoLConfig.Machines config = GTMQoLConfig.get().machines;"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/GTMQoL.java"
snippet = "if (config.machines.electricImplosionCompressor) ElectricImplosion.init(modBus);"
+++
One init/recipe method per machine in GTMQoLMultiblocks (SAF, DTFR, ILCR); the electric implosion compressor, Advanced Chip Engraving Factory (multiblock.advanced-chip-engraving), crystal chamber and greenhouse have their own classes, initialised from GTMQoL and given recipes in GTMQoLAddon. Lang and models are datagen'd. These controllers, the void miner (common/voidminer) and the fishing pond (common/fishingpond) are crafted in the magical assembler. Gregified, modular and steam multiblocks live elsewhere.