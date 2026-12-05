
package com.abhorrence.chemistry.environment;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldEnvironment {

    public static final double DEFAULT_TEMPERATURE = 300.0;
    public static final double END_TEMPERATURE = 10.0;

    private static final ResourceLocation END_DIMENSION =
            new ResourceLocation("minecraft", "the_end");

    public static double getTemperature(World world, BlockPos pos) {
        if (world.getDimensionKey().getLocation().equals(END_DIMENSION)) {
            return END_TEMPERATURE;
        }

        return DEFAULT_TEMPERATURE;
    }
}
