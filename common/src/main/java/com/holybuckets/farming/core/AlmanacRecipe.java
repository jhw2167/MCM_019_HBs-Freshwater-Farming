package com.holybuckets.farming.core;

import com.holybuckets.farming.Constants;
import com.holybuckets.farming.FreshwaterFarmingMain;
import com.holybuckets.farming.LoggerProject;
import com.holybuckets.farming.config.ModConfig;
import com.holybuckets.farming.item.ModItems;
import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.PlayerCraftedEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class AlmanacRecipe {

    private static final String CLASS_ID = "005";
    public static final ResourceLocation ID = new ResourceLocation(Constants.MOD_ID, "farmers_almanac");

    public static void init(EventRegistrar reg) {
        reg.registerOnPlayerCrafted(() -> Items.AIR, AlmanacRecipe::onPlayerCrafted);
    }

    private static void onPlayerCrafted(PlayerCraftedEvent event) {
        if(!(event.getCraftSlots().getItems().size()==9)) return;
        int countBooks = 0;
        boolean hasSeed = false;
        for(ItemStack stack : event.getCraftSlots().getItems()) {
            if(stack.is(Items.BOOK)) countBooks++;
            else if(getSeeds().contains(stack.getItem())) hasSeed = true;
        }
        if(countBooks==8 && hasSeed) {
            event.getCraftSlots().setItem(4, new ItemStack(ModItems.farmersAlmanac));
        }
    }


    private static Set<Item> getSeeds() {
        return CropGrowthManager.getSeeds();
    }

}
