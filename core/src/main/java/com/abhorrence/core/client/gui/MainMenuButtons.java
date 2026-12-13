package com.abhorrence.core.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.datafix.codec.DatapackCodec;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;

import java.util.Properties;

import net.minecraftforge.client.event.GuiScreenEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.abhorrence.core.world.AsteroidInstaller;

import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

public final class MainMenuButtons {

    private static final Logger LOGGER =
            LogManager.getLogger("Abhorrence");

    private MainMenuButtons() {}

    public static void initialize(GuiScreenEvent.InitGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        int centerX = event.getGui().width / 2;
        int buttonY = event.getGui().height / 4 + 48;

        Path savesDirectory = minecraft.gameDir.toPath().resolve("saves");
        Path worldDirectory = savesDirectory.resolve("world");
        Path levelFile = worldDirectory.resolve("level.dat");

        boolean worldExists = Files.isRegularFile(levelFile);

        // Continue button
        Button continueButton = new Button(
                centerX - 100,
                buttonY,
                98,
                20,
                new StringTextComponent("Continue"),
                button -> continueRun()
        );

        continueButton.active = worldExists;

        // New Run button
        Button newRunButton = new Button(
                centerX + 2,
                buttonY,
                98,
                20,
                new StringTextComponent("New Run"),
                button -> requestNewRun()
        );

        event.addWidget(continueButton);
        event.addWidget(newRunButton);
    }


    private static void continueRun() {
        Minecraft minecraft = Minecraft.getInstance();

        Path worldPath = minecraft.gameDir.toPath()
                .resolve("saves")
                .resolve("world")
                .resolve("level.dat");

        if (!Files.isRegularFile(worldPath)) {
            LOGGER.error("Cannot continue: world save does not exist");
            return;
        }

        LOGGER.info("Loading existing Abhorrence world...");

        minecraft.loadWorld("world");
    }

    private static void deleteWorldDirectory(Path directory)
            throws IOException {

        if (!Files.exists(directory)) {
            return;
        }

        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {

            @Override
            public FileVisitResult visitFile(
                    Path file,
                    BasicFileAttributes attributes
            ) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(
                    Path dir,
                    IOException exception
            ) throws IOException {
                if (exception != null) {
                    throw exception;
                }

                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void requestNewRun() {
        Minecraft minecraft = Minecraft.getInstance();

        Path worldDirectory = minecraft.gameDir.toPath()
                .resolve("saves")
                .resolve("world");

        if (!Files.exists(worldDirectory)) {
            createNewRun();
            return;
        }

        Screen parent = minecraft.currentScreen;

        minecraft.displayGuiScreen(new ConfirmScreen(
                confirmed -> {
                    if (!confirmed) {
                        minecraft.displayGuiScreen(parent);
                        return;
                    }

                    LOGGER.info("User confirmed world deletion");

                    try {
                        deleteWorldDirectory(worldDirectory);
                        LOGGER.info("Previous world deleted");

                        createNewRun();

                    } catch (IOException exception) {
                        LOGGER.error("Failed to delete previous world", exception);
                        minecraft.displayGuiScreen(parent);
                    }
                },
                new StringTextComponent("Delete previous run?"),
                new StringTextComponent(
                        "This will permanently delete your previous world and all its data!"
                ),
                new StringTextComponent("Delete and create"),
                new StringTextComponent("Cancel")
        ));
    }


    private static void createNewRun() {
        Minecraft minecraft = Minecraft.getInstance();

        Path worldDirectory = minecraft.gameDir.toPath()
                .resolve("saves")
                .resolve("world");

        // Prevent overwriting an existing run
        //if (Files.exists(worldDirectory)) {
        //    LOGGER.error("Cannot create New Run: world directory already exists");
        //    return;
        //}

        LOGGER.info("Creating new Hardcore world...");

        DynamicRegistries.Impl registries =
                DynamicRegistries.func_239770_b_();

        WorldSettings worldSettings = new WorldSettings(
                "Abhorrence",
                GameType.SURVIVAL,
                true,
                Difficulty.HARD,
                false,
                new GameRules(),
                DatapackCodec.VANILLA_CODEC
        );

        DimensionGeneratorSettings generatorSettings =
                DimensionGeneratorSettings.func_242753_a(
                        registries,
                        new Properties()
                );

        System.out.println(
                "[Abhorrence] Experimental settings: "
                        + generatorSettings.func_236229_j_()
        );

        minecraft.createWorld(
                "world",
                worldSettings,
                registries,
                generatorSettings
        );

        boolean asteroidInstalled = AsteroidInstaller.install(worldDirectory);

        if (!asteroidInstalled) {
            LOGGER.error("New Run created, but asteroid installation failed!");
        }

        LOGGER.info("New Run creation requested");
    }
}
