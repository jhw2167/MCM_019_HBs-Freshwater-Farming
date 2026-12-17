package com.holybuckets.farming.block;

import com.holybuckets.farming.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class FreshwaterCauldronBlock extends LayeredCauldronBlock {

    private static final Map<Item, CauldronInteraction> FRESHWATER = CauldronInteraction.newInteractionMap();

    public FreshwaterCauldronBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.WATER_CAULDRON), precipitation -> false, FRESHWATER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LEVEL, MAX_FILL_LEVEL);
    }

    public static void registerInteractions(Item freshwaterBucket) {
        FRESHWATER.putAll(CauldronInteraction.WATER);
        FRESHWATER.remove(Items.POTION);
        FRESHWATER.put(Items.BUCKET, FreshwaterCauldronBlock::takeFreshwater);

        FRESHWATER.put(freshwaterBucket, FreshwaterCauldronBlock::pourFreshwater);
        CauldronInteraction.EMPTY.put(freshwaterBucket, FreshwaterCauldronBlock::pourFreshwater);
        CauldronInteraction.WATER.put(freshwaterBucket, FreshwaterCauldronBlock::pourFreshwater);
        CauldronInteraction.LAVA.put(freshwaterBucket, FreshwaterCauldronBlock::pourFreshwater);
        CauldronInteraction.POWDER_SNOW.put(freshwaterBucket, FreshwaterCauldronBlock::pourFreshwater);
    }

    private static InteractionResult takeFreshwater(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        return CauldronInteraction.fillBucket(state, level, pos, player, hand, stack, new ItemStack(ModItems.freshwaterBucket),
            s -> s.getValue(LEVEL) == MAX_FILL_LEVEL, SoundEvents.BUCKET_FILL);
    }

    private static InteractionResult pourFreshwater(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        BlockState filled = ModBlocks.freshwaterCauldron.defaultBlockState().setValue(LEVEL, MAX_FILL_LEVEL);
        return CauldronInteraction.emptyBucket(level, pos, player, hand, stack, filled, SoundEvents.BUCKET_EMPTY);
    }

}
