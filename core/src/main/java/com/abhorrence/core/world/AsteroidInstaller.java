package com.abhorrence.core.world;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class AsteroidInstaller {

    private static final Logger LOGGER =
            LogManager.getLogger("Abhorrence");

    private AsteroidInstaller() {}

    public static boolean install(Path worldDirectory) {
        Path regionDirectory = worldDirectory
                .resolve("DIM1")
                .resolve("region");

        try (InputStream resource =
                     AsteroidInstaller.class.getResourceAsStream("/asteroid.zip")) {

            if (resource == null) {
                LOGGER.error("asteroid.zip not found in mod resources");
                return false;
            }

            Files.createDirectories(regionDirectory);

            int installed = 0;

            try (ZipInputStream zip = new ZipInputStream(resource)) {
                ZipEntry entry;

                while ((entry = zip.getNextEntry()) != null) {
                    String name = entry.getName();

                    // Accept only region/*.mca
                    if (entry.isDirectory()
                            || !name.matches("region/r\\.-?\\d+\\.-?\\d+\\.mca")) {
                        zip.closeEntry();
                        continue;
                    }

                    String filename = name.substring("region/".length());
                    Path destination = regionDirectory.resolve(filename);

                    Files.copy(
                            zip,
                            destination,
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    zip.closeEntry();
                    installed++;

                    LOGGER.info("Installed asteroid region: {}", filename);
                }
            }

            if (installed == 0) {
                LOGGER.error("No region files found in asteroid.zip");
                return false;
            }

            LOGGER.info("Asteroid installation completed: {} region files", installed);
            return true;

        } catch (IOException exception) {
            LOGGER.error("Failed to install asteroid", exception);
            return false;
        }
    }
}
