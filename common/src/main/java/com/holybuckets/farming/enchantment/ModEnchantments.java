package com.holybuckets.farming.enchantment;

import com.holybuckets.farming.Constants;
import com.holybuckets.farming.platform.Services;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantments {

    public static final String PURIFICATION_ID = "purification";
    public static final String FULLER_ID = "fuller";
    public static final String DRAINING_ID = "draining";

    public static final Enchantment PURIFICATION = new BucketEnchantment(Enchantment.Rarity.RARE, 1, 20, 0);
    public static final Enchantment FULLER = new BucketEnchantment(Enchantment.Rarity.VERY_RARE, 3, 10, 10);
    public static final Enchantment DRAINING = new BucketEnchantment(Enchantment.Rarity.VERY_RARE, 3, 10, 10);

    public static void initialize() {
        Services.PLATFORM.registerEnchantments();
    }

    public static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
