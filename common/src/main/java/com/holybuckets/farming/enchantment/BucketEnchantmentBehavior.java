package com.holybuckets.farming.enchantment;

import com.holybuckets.farming.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Static utility for implementating:
 *   * - Purification: water buckets filled from mud
 *   * - Fuller: water buckets place more than one source block
 *   * - Draining: water buckets remove more than one source block
 *
 */
public class BucketEnchantmentBehavior {

    public static int getLevel(Enchantment enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    public static boolean hasBucketEnchantment(ItemStack stack) {
        if (!stack.isEnchanted()) return false;
        return getLevel(ModEnchantments.PURIFICATION, stack) > 0
            || getLevel(ModEnchantments.FULLER, stack) > 0
            || getLevel(ModEnchantments.DRAINING, stack) > 0;
    }

    public static boolean isWaterBucket(BucketItem bucket) {
        return bucket == Items.WATER_BUCKET || bucket == ModItems.freshwaterBucket;
    }

    public static void copyEnchantments(ItemStack from, ItemStack to) {
        EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(from), to);
        if (from.hasCustomHoverName()) to.setHoverName(from.getHoverName());
    }

    public static int areaSide(int enchantmentLevel) {
        return enchantmentLevel + 1;
    }

    @Nullable
    public static ItemStack onBucketFilled(ItemStack empty, ItemStack filled) {
        if (!hasBucketEnchantment(empty)) return null;

        if (getLevel(ModEnchantments.PURIFICATION, empty) > 0 && filled.is(Items.WATER_BUCKET)) {
            ItemStack fresh = new ItemStack(ModItems.freshwaterBucket);
            copyEnchantments(empty, fresh);
            return fresh;
        }
        copyEnchantments(empty, filled);
        return null;
    }


    @Nullable
    public static InteractionResultHolder<ItemStack> beforeEmptyBucketUse(Level level, Player player, ItemStack stack, BlockHitResult hit) {
        if (hit.getType() != HitResult.Type.BLOCK) return null;

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(face), face, stack)) return null;

        if (getLevel(ModEnchantments.PURIFICATION, stack) > 0 && level.getBlockState(pos).is(Blocks.MUD)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, Blocks.SLIME_BLOCK.defaultBlockState());
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        int draining = getLevel(ModEnchantments.DRAINING, stack);
        if (draining > 0 && !level.isClientSide() && isWaterSource(level, pos)) {
            int side = areaSide(draining);
            drainConnected(level, pos, side * side - 1);
        }
        return null;
    }

    /** Breadth first from the clicked source, removing up to limit connected water source blocks. */
    private static void drainConnected(Level level, BlockPos origin, int limit) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(origin);
        visited.add(origin);

        int remaining = limit;
        while (!queue.isEmpty() && remaining > 0) {
            BlockPos current = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!visited.add(next) || !isWaterSource(level, next)) continue;

                BlockState state = level.getBlockState(next);
                if (!(state.getBlock() instanceof LiquidBlock liquid)) continue;
                liquid.pickupBlock(level, next, state);
                queue.add(next);
                if (--remaining == 0) return;
            }
        }
    }

    private static boolean isWaterSource(Level level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource();
    }


    //** FULL BUCKET USE (after vanilla placed the first source)

    /** Fills the rest of a square centred on where vanilla placed water; positions that refuse water are skipped. */
    public static void fillAround(BucketItem bucket, Level level, Player player, BlockHitResult hit, int fullerLevel) {
        if (hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos clicked = hit.getBlockPos();
        boolean intoClicked = bucket == Items.WATER_BUCKET && level.getBlockState(clicked).getBlock() instanceof LiquidBlockContainer;
        BlockPos center = intoClicked ? clicked : clicked.relative(hit.getDirection());

        int side = areaSide(fullerLevel);
        int start = -((side - 1) / 2);
        for (int dx = start; dx < start + side; dx++) {
            for (int dz = start; dz < start + side; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos target = center.offset(dx, 0, dz);
                if (!level.mayInteract(player, target)) continue;
                bucket.emptyContents(player, level, target, null);
            }
        }
    }

}
