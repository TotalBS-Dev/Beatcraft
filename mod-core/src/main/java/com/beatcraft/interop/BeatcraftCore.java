package com.beatcraft.interop;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class BeatcraftCore {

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

            var bytes = stream.readAllBytes();
            var hash = java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(bytes));

            var dir = java.nio.file.Path.of(System.getProperty("java.io.tmpdir"), "beatcraft-natives");
            Files.createDirectories(dir);
            var target = dir.resolve("beatcraft_core-" + hash + suffix);

            if (!Files.exists(target)) {
                // write elsewhere first, so a crash can't leave a half-written library at target
                var partial = Files.createTempFile(dir, "partial", suffix);
                Files.write(partial, bytes);
                try {
                    Files.move(partial, target, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException e) {
                    if (!Files.exists(target)) throw e; // otherwise another instance got there first
                    Files.deleteIfExists(partial);
                }
            }

            System.load(target.toAbsolutePath().toString());
        } catch (IOException | java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to load native beatcraft_core library", e);
        }
    }

    /// Initializes all native systems.
    public static native void init();

}
