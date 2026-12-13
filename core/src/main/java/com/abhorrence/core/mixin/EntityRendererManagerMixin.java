
package com.abhorrence.core.mixin;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRendererManager.class)
public abstract class EntityRendererManagerMixin {

    @Inject(
            method = "squareDistanceTo",
            at = @At("HEAD"),
            cancellable = true
    )
    private void abhorrence$handleMissingCamera(
            Entity entity,
            CallbackInfoReturnable<Double> cir
    ) {
        EntityRendererManager manager =
                (EntityRendererManager) (Object) this;

        if (manager.info == null) {
            cir.setReturnValue(Double.MAX_VALUE);
        }
    }
}
