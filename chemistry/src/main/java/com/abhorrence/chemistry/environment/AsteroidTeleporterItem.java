
package com.abhorrence.chemistry.environment;

import com.abhorrence.chemistry.ChemistryMod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.nbt.CompoundNBT;

public class AsteroidTeleporterItem extends Item {

    private static final RegistryKey<World> END =
            RegistryKey.getOrCreateKey(
                    Registry.WORLD_KEY,
                    new ResourceLocation("minecraft", "the_end")
            );

    private static final String HAS_END_POS = "chemistry_has_end_pos";

    private static final String END_X = "chemistry_end_x";
    private static final String END_Y = "chemistry_end_y";
    private static final String END_Z = "chemistry_end_z";
    private static final String END_YAW = "chemistry_end_yaw";
    private static final String END_PITCH = "chemistry_end_pitch";

    private static final String RETURN_DIM = "chemistry_return_dimension";
    private static final String RETURN_X = "chemistry_return_x";
    private static final String RETURN_Y = "chemistry_return_y";
    private static final String RETURN_Z = "chemistry_return_z";
    private static final String RETURN_YAW = "chemistry_return_yaw";
    private static final String RETURN_PITCH = "chemistry_return_pitch";

    public AsteroidTeleporterItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(
            World world,
            PlayerEntity player,
            Hand hand
    ) {
        ItemStack stack = player.getHeldItem(hand);

        if (world.isRemote) {
            return ActionResult.resultSuccess(stack);
        }

        if (!(player instanceof ServerPlayerEntity)) {
            return ActionResult.resultFail(stack);
        }

        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        MinecraftServer server = serverPlayer.getServer();

        if (server == null) {
            return ActionResult.resultFail(stack);
        }

        CompoundNBT data = serverPlayer.getPersistentData();

        if (world.getDimensionKey().equals(END)) {
            returnFromEnd(serverPlayer, server, data);
        } else {
            travelToEnd(serverPlayer, server, data);
        }

        return ActionResult.resultSuccess(stack);
    }

    private static void travelToEnd(
            ServerPlayerEntity player,
            MinecraftServer server,
            CompoundNBT data
    ) {
        ServerWorld end = server.getWorld(END);

        if (end == null) {
            player.sendStatusMessage(
                    new StringTextComponent("End dimension is unavailable!"),
                    true
            );
            return;
        }

        // Save the current dimension and position.
        data.putString(
                RETURN_DIM,
                player.world.getDimensionKey().getLocation().toString()
        );

        data.putDouble(RETURN_X, player.getPosX());
        data.putDouble(RETURN_Y, player.getPosY());
        data.putDouble(RETURN_Z, player.getPosZ());
        data.putFloat(RETURN_YAW, player.rotationYaw);
        data.putFloat(RETURN_PITCH, player.rotationPitch);

        // Restore the previous End position or use the initial spawn.
        double x = 0.0;
        double y = 100.0;
        double z = 0.0;
        float yaw = 0.0F;
        float pitch = 0.0F;

        if (data.getBoolean(HAS_END_POS)) {
            x = data.getDouble(END_X);
            y = data.getDouble(END_Y);
            z = data.getDouble(END_Z);
            yaw = data.getFloat(END_YAW);
            pitch = data.getFloat(END_PITCH);
        }

        player.teleport(end, x, y, z, yaw, pitch);
    }

    private static void returnFromEnd(
            ServerPlayerEntity player,
            MinecraftServer server,
            CompoundNBT data
    ) {
        // Save the current End position.
        data.putBoolean(HAS_END_POS, true);

        data.putDouble(END_X, player.getPosX());
        data.putDouble(END_Y, player.getPosY());
        data.putDouble(END_Z, player.getPosZ());
        data.putFloat(END_YAW, player.rotationYaw);
        data.putFloat(END_PITCH, player.rotationPitch);

        // Restore the previous dimension.
        if (!data.contains(RETURN_DIM)) {
            player.sendStatusMessage(
                    new StringTextComponent("No return location saved!"),
                    true
            );
            return;
        }

        ResourceLocation location =
                new ResourceLocation(data.getString(RETURN_DIM));

        RegistryKey<World> dimension =
                RegistryKey.getOrCreateKey(Registry.WORLD_KEY, location);

        ServerWorld destination = server.getWorld(dimension);

        if (destination == null) {
            player.sendStatusMessage(
                    new StringTextComponent("Return dimension is unavailable!"),
                    true
            );
            return;
        }

        double x = data.getDouble(RETURN_X);
        double y = data.getDouble(RETURN_Y);
        double z = data.getDouble(RETURN_Z);

        float yaw = data.getFloat(RETURN_YAW);
        float pitch = data.getFloat(RETURN_PITCH);

        player.teleport(destination, x, y, z, yaw, pitch);
    }
}
