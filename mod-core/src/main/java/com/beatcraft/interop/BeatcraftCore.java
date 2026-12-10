package com.beatcraft.interop;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class BeatcraftCore {

    static {
        // Force load classes for rust
        // var _v = X.class;
        loadNativeLibrary();
    }

    private static void loadNativeLibrary() {
        var os = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT);
        var arch = System.getProperty("os.arch").toLowerCase(java.util.Locale.ROOT);

        var cpu = switch (arch) {
            case "amd64", "x86_64" -> "x86_64";
            case "aarch64", "arm64" -> "aarch64";
            default -> throw new RuntimeException("Unsupported CPU: " + arch);
        };

        var platform = os.startsWith("windows") ? "windows"
            : os.startsWith("mac") ? "macos"
            : "linux";

        var fileName = System.mapLibraryName("beatcraft_core"); // adds lib prefix and extension
        var resourcePath = "/natives/" + platform + "-" + cpu + "/" + fileName;
        var suffix = fileName.substring(fileName.lastIndexOf('.'));

        try (var stream = BeatcraftCore.class.getResourceAsStream(resourcePath)) {
            if (stream == null) throw new RuntimeException("Native library not found: " + resourcePath);

            var temp = File.createTempFile("beatcraft_core", suffix);
            temp.deleteOnExit();

            Files.copy(stream, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.load(temp.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load native beatcraft_core library", e);
        }
    }

}
