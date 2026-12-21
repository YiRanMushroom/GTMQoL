+++
title = "PB industrial beehive: expected hive-trip output per bee, flower requirement, upgrades, custom slot layout"
keys = [ "advanced beehive", "comb block", "isflowerblock", "isfloweritem", "pb_beehive", "productive bees", "productivity upgrade" ]
updated = "2026-10-19 20:08:34"
checked = "2026-11-07"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeehiveLogic.java"
snippet = "enum BeehiveLogic implements GTRecipeType.ICustomRecipeLogic {"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeehiveLogic.java"
snippet = "private static boolean isFlower(Bee bee, ItemStack stack) {"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeeMachineUI.java"
snippet = "final class BeeMachineUI {"
+++
Mirrors AdvancedBeehiveBlockEntity.beeReleasePostAction (last matching hive recipe). Bees without a hive recipe (lumber, quarry, dye...) and babies get nothing. Layout not enforced, logic scans every slot. The isFlowerBlock check made time crystal/sculk/silky bees work. Not done: gene sampler and breeding upgrades.

UI of all five PB machines (since 2026-12-21, the user found the plain grids odd): src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeeMachineUI.java. One Arrangement per machine builds both the window and the recipe viewer page when GTCEu asks for the item inputs; the other layout builders do nothing. Arranged after PB's own screens, but the icons (textures/gui/overlay/pb) and progress bars (textures/gui/progress_bar/pb) are our own drawings: PB's are All Rights Reserved. The user: needn't look the same, GT style is fine, but not just boxes.