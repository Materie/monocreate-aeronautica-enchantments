package local.monocreate.enchantments.mixin;

import local.monocreate.enchantments.Silence;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.equipment.tool.CardboardSwordItem", remap = false)
public abstract class CardboardSwordMixin {
    @Inject(method = "supportsEnchantment", at = @At("HEAD"), cancellable = true)
    private void silence$support(ItemStack stack, Holder<Enchantment> enchantment, CallbackInfoReturnable<Boolean> cir) {
        if (enchantment.is(Silence.KEY)) cir.setReturnValue(true);
    }

    @Inject(method = "isBookEnchantable", at = @At("HEAD"), cancellable = true)
    private void silence$book(ItemStack stack, ItemStack book, CallbackInfoReturnable<Boolean> cir) {
        var enchantments = book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        boolean hasSilence = false;
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (enchantment.is(Silence.KEY)) hasSilence = true;
            else if (!enchantment.is(Enchantments.KNOCKBACK)) return;
        }
        if (hasSilence) cir.setReturnValue(true);
    }
}
