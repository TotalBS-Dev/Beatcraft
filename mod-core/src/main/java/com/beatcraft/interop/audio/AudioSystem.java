package com.beatcraft.interop.audio;

import org.lwjgl.openal.AL10;

public class AudioSystem {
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

    private static native void fromExisting(long device, long context, AudioSystem instance);
    private native void destroy();

    /// Used by native code.
    @SuppressWarnings("unused")
    private long handle;

    public AudioSystem(long device, long context) {
        fromExisting(device, context, this);
    }

    public native void update();

}
