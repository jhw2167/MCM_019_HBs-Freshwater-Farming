package com.holybuckets.farming.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * Treasure-only enchantment that applies to buckets; never offered by an enchanting table.
 */
public class BucketEnchantment extends Enchantment {

    private static final EquipmentSlot[] HANDS = { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND };

    private final int maxLevel;
    private final int baseCost;
    private final int costPerLevel;

    public BucketEnchantment(Rarity rarity, int maxLevel, int baseCost, int costPerLevel) {
        super(rarity, EnchantmentCategory.BREAKABLE, HANDS);
        this.maxLevel = maxLevel;
        this.baseCost = baseCost;
        this.costPerLevel = costPerLevel;
    }

    @Override
    public int getMaxLevel() {
        return maxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return baseCost + (level - 1) * costPerLevel;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    /** Any bucket, one at a time so an anvil never enchants a whole stack at once. */
    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getCount() == 1 && stack.getItem() instanceof BucketItem;
    }

}
