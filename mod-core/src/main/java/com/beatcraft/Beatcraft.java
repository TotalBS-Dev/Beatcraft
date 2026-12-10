package com.beatcraft;

import com.beatcraft.vr.Vr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;

public final class Beatcraft {
    public static final String MOD_ID = "beatcraft";
    public static final String MOD_NAME = "Beatcraft";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init(Predicate<String> isModLoaded) {
        Vr.init(isModLoaded);
        LOGGER.info("{} loaded", MOD_NAME);
        // Write common init code here.
    }
}
