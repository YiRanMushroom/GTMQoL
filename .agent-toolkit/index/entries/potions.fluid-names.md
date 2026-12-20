+++
title = "Potion fluid names: potion item keys (gtceu bug) plus potency/duration so normal/long/strong differ"
keys = [ "fluid.gtceu.potion.effect", "raw key" ]
updated = "2026-10-19 20:08:35"
checked = "2026-11-07"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/PotionFluidNameMixin.java"
snippet = "public class PotionFluidNameMixin {"
+++
GTCEu names potion fluids with the potion item's keys itself since 1.21 build 165 (#5688; our gtceufix PotionFluidTypeMixin is deleted). PotionFluidNameMixin is on both branches.