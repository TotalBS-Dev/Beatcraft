package com.beatcraft.interop.audio;

import com.beatcraft.interop.BeatcraftNativeError;
import com.beatcraft.interop.Result;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public final class Audio {
    /// This is set and used by rust.
    /// `final` can cause issues with caching/visibility.
    @SuppressWarnings({"unused", "FieldMayBeFinal"})
    private long handle;

    public long getHandle() {
        return handle;
    }

    /// This creates an Audio from a raw ID and does
    /// not guarantee that the Audio object is valid.
    public static Audio fromRaw(long handle) {
        var a = new Audio();
        a.handle = handle;
        return a;
    }

    private Audio() {
    }

    /// Loads audio from a `.ogg` audio file.
    public static native Result<Audio> loadFromFile(AudioSystem audioSystem, Path path);

    /// Tries to start playing the audio.
    /// If the audio is not ready or some other error has occurred,
    /// then a `BeatcraftNativeError` is returned.
    public native @Nullable BeatcraftNativeError play();
    /// Tells the audio to start playing as soon as it's ready.
    public native void queuePlay();
    public native void pause();
    public native void stop();
    public native @Nullable BeatcraftNativeError seek(float second);

    public native boolean isPlaying();
    public native boolean isPaused();
    public native boolean isStopped();
    /// Returns NAN if the audio is not valid.
    public native float positionSeconds();
    /// Returns NAN if the audio is not valid.
    public native float speed();
    /// Returns NAN if the audio is not valid.
    public native float volume();

    /// In rare cases the audio length may be unavailable, thus returning null.
    public native @Nullable Float lengthSeconds();

    public native void setVolume(float volume);
    /// Sets the speed/pitch
    public native void setSpeed(float speed);
    /// Resets playback speed to 1.0
    public native void resetSpeed();
    /// Enables obstacle muffling effect.
    public native void enableFx();
    /// Disables obstacle muffling effect.
    public native void disableFx();

    /// Destroys the underlying audio object.
    /// continuing to use the audio after this
    /// will do nothing or return errors, nulls, or Nans.
    public native void destroy();

    /// Checks if the Audio's handle exists on the rust side.
    public native boolean isValid();
}
