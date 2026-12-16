package com.beatcraft.interop;

public class BeatcraftNativeError extends Throwable {
    public final String error;
    public final String message;

    public BeatcraftNativeError(String error, String message) {
        this.error = error;
        this.message = message;
    }

    @Override
    public String getMessage() {
        return "[Native Error] " + error + ": " + message;
    }
}
