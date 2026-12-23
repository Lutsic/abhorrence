package com.abhorrence.chemistry.recipe;

import net.minecraft.util.ResourceLocation;

public class RecipeModifications {

    public static void apply(RecipeEditor editor) {
        editor.remove("mekanism:rotary/hydrogen");
        editor.remove("mekanism:rotary/lithium");

        editor.remove("mekanism:module_frost_walker_unit");
        editor.remove("mekanism:metallurgic_infuser");
        editor.remove("mekanism:steel_casing");
        editor.remove("mekanism:control_circuit/basic");
        editor.remove("pneumaticcraft:amadron_tablet");
        editor.remove("mekanism:transmitter/universal_cable/basic");
        editor.remove("pneumaticcraft:explosion_crafting/compressed_iron_ingot");
        editor.remove("pneumaticcraft:explosion_crafting/compressed_iron_block");
        editor.remove("pneumaticcraft:pressure_chamber/compressed_iron_ingot");
        editor.remove("pneumaticcraft:pressure_chamber/compressed_iron_block");

        editor.remove("appliedenergistics2:inscriber/engineering_processor");
        editor.remove("appliedenergistics2:inscriber/engineering_processor_print");
        editor.remove("appliedenergistics2:inscriber/logic_processor");
        editor.remove("appliedenergistics2:inscriber/calculation_processor");
        editor.remove("appliedenergistics2:inscriber/logic_processor_print");

        // хлеб всему голова
        editor.remove("minecraft:bread");
        editor.remove("appliedenergistics2:smelting/bread");
        editor.remove("appliedenergistics2:grinder/flour");

        //vehicles
        editor.remove("vehicle:fluid_extractor");
        editor.remove("vehicle:fluid_mixer");
        editor.remove("vehicle:fluid_pump");
        editor.remove("vehicle:fluid_pipe");
        editor.remove("vehicle:panel");

        //guns
        editor.remove("cgm:assault_rifle");
        editor.remove("cgm:bazooka");
        editor.remove("cgm:grenade_launcher");
        editor.remove("cgm:heavy_rifle");
        editor.remove("cgm:machine_pistol");
        editor.remove("cgm:mini_gun");
        editor.remove("cgm:pistol");
        editor.remove("cgm:rifle");
        editor.remove("cgm:shotgun");

        //AE2 Network
        editor.remove("appliedenergistics2:network/blocks/inscribers");
        editor.remove("appliedenergistics2:network/blocks/crystal_processing_charger");
        editor.remove("appliedenergistics2:network/blocks/quantum_ring");
        editor.remove("appliedenergistics2:network/blocks/spatial_io_port");
        editor.remove("appliedenergistics2:network/blocks/storage_drive");
        editor.remove("appliedenergistics2:network/blocks/storage_chest");
        editor.remove("appliedenergistics2:network/blocks/interfaces_interface");
        editor.remove("appliedenergistics2:network/blocks/fluid_interfaces_interface");
        editor.remove("appliedenergistics2:network/blocks/cell_workbench");
        editor.remove("appliedenergistics2:network/blocks/io_port");
        editor.remove("appliedenergistics2:network/blocks/io_condenser");
        editor.remove("appliedenergistics2:network/blocks/energy_energy_acceptor");
        editor.remove("appliedenergistics2:network/blocks/energy_vibration_chamber");
        editor.remove("appliedenergistics2:network/blocks/crystal_processing_quartz_growth_accelerator");
        editor.remove("appliedenergistics2:network/crafting/cpu_crafting_unit");
        editor.remove("appliedenergistics2:network/crafting/molecular_assembler");
        editor.remove("appliedenergistics2:network/blocks/spatial_anchor");
        editor.remove("appliedenergistics2:materials/basiccard");
        editor.remove("appliedenergistics2:network/cells/empty_storage_cell");
        editor.remove("appliedenergistics2:network/wireless_part");
        editor.remove("appliedenergistics2:network/crafting/patterns_blank");

        editor.remove("appliedenergistics2:network/cells/storage_cell_1k");
        editor.remove("appliedenergistics2:network/cells/storage_cell_4k");
        editor.remove("appliedenergistics2:network/cells/storage_cell_16k");
        editor.remove("appliedenergistics2:network/cells/storage_cell_64k");

        editor.remove("appliedenergistics2:network/cells/fluid_storage_cell_1k");
        editor.remove("appliedenergistics2:network/cells/fluid_storage_cell_4k");
        editor.remove("appliedenergistics2:network/cells/fluid_storage_cell_16k");
        editor.remove("appliedenergistics2:network/cells/fluid_storage_cell_64k");

        editor.remove("appliedenergistics2:network/blocks/");

    }
}
