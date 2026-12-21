+++
title = "ToolRecipeHandlerMixin: electric tools couldn't be crafted with a charged or untouched power unit (1.21)"
keys = [ "chainsaw", "drill", "electric tool", "power unit" ]
updated = "2026-12-21 14:30:00"
checked = "2026-12-21"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/ToolRecipeHandlerMixin.java"
snippet = "public class ToolRecipeHandlerMixin {"
+++
GTCEu 1.21's ElectricItem constructor writes ENERGY_CONTENT (max, 0) to the stack. addElectricToolRecipe reads the power unit's capacity and then uses the same stack as ingredient, which becomes a strict component match. Measured on build 165 with the real recipe: untouched and charged units didn't match, only an empty one of the default capacity. We read from a copy. 1.20.1 doesn't write on read. Not reported upstream (searched 2026-12-21); older, different and fixed: #1386, #3965.
