package com.beatcraft;

import com.beatcraft.interop.BeatcraftCore;
import com.beatcraft.interop.audio.Audio;
import com.beatcraft.interop.audio.AudioSystem;
import com.beatcraft.vr.Vr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;

public final class Beatcraft {
    public static final String MOD_ID = "beatcraft";
    public static final String MOD_NAME = "Beatcraft";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AudioSystem audioSystem = null;

    public static Audio testAudio;

    public static void init(Predicate<String> isModLoaded) {
        Vr.init(isModLoaded);
        BeatcraftCore.init();
        LOGGER.info("Initialized core library.");
        LOGGER.info("{} loaded", MOD_NAME);
        // Write common init code here.
    }

    @SuppressWarnings("unused")
    public static void logInfo(String msg) {
        LOGGER.info("NATIVE: {}", msg);
    }

    @SuppressWarnings("unused")
    public static void logWarn(String msg) {
        LOGGER.warn("NATIVE: {}", msg);
    }

    @SuppressWarnings("unused")
    public static void logDebug(String msg) {
        LOGGER.debug("NATIVE: {}", msg);
    }

    @SuppressWarnings("unused")
    public static void logError(String msg) {
        LOGGER.error("NATIVE: {}", msg);
    }

    public static void onFrame() {
        if (audioSystem != null) audioSystem.update();
    }

}
