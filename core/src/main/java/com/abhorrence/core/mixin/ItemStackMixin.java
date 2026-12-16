package com.abhorrence.core.mixin;

import com.abhorrence.core.client.ClientKnowledgeCache;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(
            method = "getDisplayName",
            at = @At("HEAD"),
            cancellable = true
    )
    private void abhorrence$customDisplayName(
            CallbackInfoReturnable<ITextComponent> cir
    ) {
        ItemStack stack = (ItemStack) (Object) this;

        ResourceLocation itemId =
                stack.getItem().getRegistryName();

        if (itemId == null) {
            return;
        }

        String name = ClientKnowledgeCache
                .getCustomName(itemId)
                .orElse("");

        cir.setReturnValue(new StringTextComponent(name));
    }
}