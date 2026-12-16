package com.beatcraft.interop.audio;

import org.lwjgl.openal.AL10;

public final class AudioSystem {
    private static boolean initialized;

    public static void init() {
        if (initialized) return;
        var ignoredClassLoad = AL10.class;
        var success = bindOpenAl();
        if (!success) {
            throw new RuntimeException("Failed to bind OpenAL functions to rust");
        }
        initialized = true;
    }

    private static native boolean bindOpenAl();

    private static native void fromExisting(AudioSystem instance);
    private native void destroy();

    /// Fetches the rust id of every Audio object that currently exists and is accessibly by java.
    public static native long[] getAllAudioIds();

    /// Used by native code.
    @SuppressWarnings("unused")
    private long handle;

    public AudioSystem() {
        fromExisting(this);
    }

    public native void update();

}
