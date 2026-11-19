package com.holybuckets.farming.mixin;

import com.holybuckets.farming.enchantment.BucketEnchantmentBehavior;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemUtils.class)
public abstract class MixinItemUtils {

    /** Every bucket fill (fluids, cauldrons, fish, milk) goes through here; enchantments follow the bucket. */
    @Inject(method = "createFilledResult(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
        at = @At("HEAD"), cancellable = true)
    private static void hbs_farming$carryBucketEnchantments(ItemStack empty, Player player, ItemStack filled, boolean preventDuplicates, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack replacement = BucketEnchantmentBehavior.onBucketFilled(empty, filled);
        if (replacement != null) {
            cir.setReturnValue(ItemUtils.createFilledResult(empty, player, replacement, preventDuplicates));
        }
    }

}
