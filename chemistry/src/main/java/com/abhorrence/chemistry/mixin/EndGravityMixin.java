
package com.abhorrence.chemistry.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Constant;

@Mixin(LivingEntity.class)
public abstract class EndGravityMixin {

    private static final ResourceLocation END =
            new ResourceLocation("minecraft", "the_end");

    private static final double GRAVITY_MULTIPLIER = 0.4;

    @ModifyVariable(
            method = "travel",
            at = @At(value = "STORE"),
            ordinal = 0
    )
    private double chemistry$modifyGravity(double gravity) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.world.getDimensionKey().getLocation().equals(END)) {
            return gravity * GRAVITY_MULTIPLIER;
        }

        return gravity;
    }
}
