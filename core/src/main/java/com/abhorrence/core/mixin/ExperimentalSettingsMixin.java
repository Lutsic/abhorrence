
package com.abhorrence.core.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class ExperimentalSettingsMixin {

    @Inject(
            method = "deleteWorld",
            at = @At("HEAD"),
            cancellable = true
    )
    private void abhorrence$skipWorldWarning(
            @Coerce Object selectionType,
            String worldName,
            boolean experimental,
            Runnable callback,
            CallbackInfo ci
    ) {

        if (("BACKUP".equals(selectionType.toString())
                || "CREATE".equals(selectionType.toString()))
                && "world".equals(worldName)) {

            Minecraft minecraft = (Minecraft) (Object) this;

            minecraft.enqueue(callback);

            ci.cancel();
        }
    }
}
