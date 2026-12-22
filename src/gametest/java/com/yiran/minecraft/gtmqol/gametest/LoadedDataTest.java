package com.yiran.minecraft.gtmqol.gametest;

import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.yiran.minecraft.gtmqol.GTMQoL;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Recipes and tags made at load time that nothing complains about when they are missing. */
@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class LoadedDataTest {

    @GameTest(template = "empty_5x5")
    public static void steamMachinesHaveCraftingRecipes(GameTestHelper helper) {
        Set<String> results = new HashSet<>();
        for (var recipe : helper.getLevel().getRecipeManager().getRecipes()) {
            results.add(BuiltInRegistries.ITEM.getKey(recipe.value().getResultItem(helper.getLevel().registryAccess())
                    .getItem()).toString());
        }
        for (String machine : List.of("wiremill", "lathe", "mixer", "extruder", "centrifuge")) {
            for (String pressure : List.of("lp", "hp")) {
                String id = GTMQoL.MOD_ID + ":" + pressure + "_steam_" + machine;
                helper.assertTrue(results.contains(id), "no recipe for " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty_5x5")
    public static void mekanismAndGregTechCircuitsAreInterchangeable(GameTestHelper helper) {
        circuit(helper, CustomTags.LV_CIRCUITS, "basic");
        circuit(helper, CustomTags.MV_CIRCUITS, "advanced");
        circuit(helper, CustomTags.HV_CIRCUITS, "elite");
        circuit(helper, CustomTags.EV_CIRCUITS, "ultimate");
        helper.succeed();
    }

    private static void circuit(GameTestHelper helper, TagKey<Item> gtTag, String tier) {
        Item mekanism = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("mekanism", tier + "_control_circuit"));
        helper.assertTrue(new ItemStack(mekanism).is(gtTag), mekanism + " isn't in " + gtTag.location());
        var commonTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "circuits/" + tier));
        for (var item : BuiltInRegistries.ITEM.getTagOrEmpty(gtTag)) {
            helper.assertTrue(item.is(commonTag), item + " isn't in " + commonTag.location());
        }
    }
}
