
package com.abhorrence.chemistry.mixin;

import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.item.EnderCrystalEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.end.DragonFightManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DragonFightManager.class)
public abstract class DragonFightMixin {

    @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
    private void disableFight(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "findOrCreateDragon()V", at = @At("HEAD"), cancellable = true)
    private void disableDragonCreation(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "tryRespawnDragon()V", at = @At("HEAD"), cancellable = true)
    private void disableRespawn(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "respawnDragon(Ljava/util/List;)V",
            at = @At("HEAD"), cancellable = true)
    private void disableRespawnSequence(List<EnderCrystalEntity> crystals, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "processDragonDeath(Lnet/minecraft/entity/boss/dragon/EnderDragonEntity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void disableDragonDeath(EnderDragonEntity dragon, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "generatePortal(Z)V", at = @At("HEAD"), cancellable = true)
    private void disablePortal(boolean previouslyKilled, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "spawnNewGateway()V", at = @At("HEAD"), cancellable = true)
    private void disableGateway(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "generateGateway(Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private void disableGatewayAt(BlockPos pos, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "dragonUpdate(Lnet/minecraft/entity/boss/dragon/EnderDragonEntity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void disableDragonUpdate(EnderDragonEntity dragon, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "onCrystalDestroyed(Lnet/minecraft/entity/item/EnderCrystalEntity;Lnet/minecraft/util/DamageSource;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void disableCrystalHandling(
            EnderCrystalEntity crystal,
            DamageSource source,
            CallbackInfo ci
    ) {
        ci.cancel();
    }
}
