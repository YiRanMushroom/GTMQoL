+++
title = "PB industrial incubator and gene extractor custom recipe logic"
keys = [ "honey treat", "pb_gene_extractor", "pb_incubator", "productive bees", "purity", "spawn egg" ]
updated = "2026-10-19 20:08:34"
checked = "2026-11-07"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/IncubatorLogic.java"
snippet = "enum IncubatorLogic implements GTRecipeType.ICustomRecipeLogic {"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/GeneExtractorLogic.java"
snippet = "enum GeneExtractorLogic implements GTRecipeType.ICustomRecipeLogic {"
+++
Not done (possible later): gene-applying treats in the incubator.
UI: src/main/java/com/yiran/minecraft/gtmqol/gregification/productivebees/BeeMachineUI.java; the gene icons follow the order GeneExtractorLogic adds the genes in, which differs between the branches (1.20: BeeAttributes.attributeList, 1.21: GeneAttribute).