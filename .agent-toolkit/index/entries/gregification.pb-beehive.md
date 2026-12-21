+++
title = "PB industrial beehive: expected hive-trip output per bee, flower requirement, upgrades, custom slot layout"
keys = [ "advanced beehive", "comb block", "isflowerblock", "isfloweritem", "pb_beehive", "productive bees", "productivity upgrade" ]
updated = "2026-10-19 20:12:37"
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
Mirrors PB's advanced beehive. Configurable bees don't count their flower block's item, so isFlowerBlock is asked too; vanilla bees use ItemTags.FLOWERS; fluid flowers checked via the fluid's source block, exact fluid 1000 mB; entity-flower bees need none. Layout not enforced, logic scans every slot. Not done: gene sampler and breeding upgrades.

UI of all five PB machines (since 2026-12-21, the user found the plain grids odd): src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeeMachineUI.java. One Arrangement per machine builds both the window and the recipe viewer page when GTCEu asks for the item inputs; the other layout builders do nothing. Arranged after PB's own screens, but the icons (textures/gui/overlay/pb) and progress bars (textures/gui/progress_bar/pb) are our own drawings: PB's are All Rights Reserved. The user: needn't look the same, GT style is fine, but not just boxes.