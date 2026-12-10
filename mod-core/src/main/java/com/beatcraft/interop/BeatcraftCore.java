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
        var os = System.getProperty("os.name").toLowerCase();
        String resourcePath;
        String suffix;
        if (os.contains("win")) {
            resourcePath = "/natives/beatcraft_core.dll";
            suffix = ".dll";
        } else {
            resourcePath = "/natives/beatcraft_core.so";
            suffix = ".so";
        }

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
