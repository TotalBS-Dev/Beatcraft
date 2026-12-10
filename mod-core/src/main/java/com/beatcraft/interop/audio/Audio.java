package com.beatcraft.interop.audio;

import com.beatcraft.interop.BeatcraftNativeError;
import com.beatcraft.interop.Result;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public class Audio {
    @SuppressWarnings("unused")
    private long handle;

    /// Loads audio from a `.ogg` audio file.
    public static native Result<Audio> loadFromFile(AudioSystem audioSystem, Path path);

    /// tries to start playing the audio.
    /// if the audio is not ready or some other error has occured,
    /// then a `BeatcraftNativeError` is returned.
    public native @Nullable BeatcraftNativeError play();
    /// Tells the audio to start playing as soon as it's ready.
    public native void queuePlay();
    public native void pause();
    public native void stop();
    public native void seek(float second);

    public native boolean isPlaying();
    public native boolean isPaused();
    public native boolean isStopped();
    public native float positionSeconds();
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

    /// Destroys the audio object.
    /// continuing to use the audio after this
    /// will do nothing or return errors.
    public native void destroy();

}
