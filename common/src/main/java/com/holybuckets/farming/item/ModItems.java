package com.holybuckets.farming.item;


import com.holybuckets.farming.Constants;
import com.holybuckets.farming.block.FreshwaterCauldronBlock;
import com.holybuckets.farming.block.ModBlocks;
import com.holybuckets.farming.platform.Services;
import com.holybuckets.foundation.item.FoundationCreativeTab;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class ModItems {
    public static Item emptyBlockItem;
    public static Item freshwaterBucket;
    public static Item farmersAlmanac;

    public static void initialize(BalmItems items) {
        //items.registerItem(() -> emptyBlockItem = new EmptyBlockItem(items.itemProperties()), id("empty_block"));
        items.registerItem(ModItems::createFreshwaterBucket, id("freshwater_bucket"));
        items.registerItem(() -> farmersAlmanac = new FarmersAlmanacItem(new Item.Properties().stacksTo(1)), id("farmers_almanac"));

        FoundationCreativeTab.register(Constants.MOD_ID, Constants.MOD_NUM, () -> new ItemLike[] {
            freshwaterBucket,
            ModBlocks.freshwaterCauldron,
            farmersAlmanac
        });
    }

    private static Item createFreshwaterBucket() {
        freshwaterBucket = Services.PLATFORM.createFreshwaterBucket(bucketProperties());
        FreshwaterCauldronBlock.registerInteractions(freshwaterBucket);
        return freshwaterBucket;
    }

    private static Item.Properties bucketProperties() {
        return new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1);
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
