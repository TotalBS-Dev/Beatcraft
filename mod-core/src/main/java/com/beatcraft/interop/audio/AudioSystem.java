package com.beatcraft.interop.audio;

import com.beatcraft.interop.BeatcraftNativeError;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.openal.AL10;

public class AudioSystem {
    private static boolean initialized;

    public static void init() {
        if (initialized) return;
        var success = bindOpenAl(
            al("alGenBuffers"), al("alGenSources"), al("alGenFilters"),
            al("alFilteri"), al("alFilterf"), al("alGetSourcei"),
            al("alSourceUnqueueBuffers"), al("alBufferData"), al("alSourceQueueBuffers"),
            al("alSourcePlay"), al("alSourcePause"), al("alSourceStop"),
            al("alSourcei"), al("alSourcef"),
            al("alDeleteSources"), al("alDeleteFilters"), al("alDeleteBuffers"),
            al("alGetError"));
        if (!success) {
            throw new RuntimeException("Failed to bind OpenAL functions to rust");
        }
        initialized = true;
    }

    private static long al(String name) {
        long address = AL10.alGetProcAddress(name);
        if (address == 0) throw new IllegalStateException("Missing OpenAL function: " + name);
        return address;
    }

    private static native boolean bindOpenAl(
        long genBuffers, long genSources, long genFilters,
        long filterI, long filterF, long getSourceI,
        long unqueueBuffers, long bufferData, long queueBuffers,
        long play, long pause, long stop,
        long sourceI, long sourceF,
        long deleteSources, long deleteFilters, long deleteBuffers,
        long getError
    );

    private static native void fromExisting(long device, long context, AudioSystem instance);
    private static native void destroy();

    /// Used by native code.
    @SuppressWarnings("unused")
    private long handle;

    public AudioSystem(long device, long context) {
        fromExisting(device, context, this);
    }

    public native void update();

}
