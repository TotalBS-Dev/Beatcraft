package com.beatcraft.interop;

@SuppressWarnings("unused")
public class BeatcraftNativeError extends Throwable {
    public final String error;
    public final String message;

    public BeatcraftNativeError(String error, String message) {
        this.error = error;
        this.message = message;
    }

}
