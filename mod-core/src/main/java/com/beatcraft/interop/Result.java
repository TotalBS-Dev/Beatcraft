package com.beatcraft.interop;

import org.jetbrains.annotations.Nullable;

public sealed interface Result<T> {
    record Ok<T>(T value) implements Result<T> {}
    record Err<T>(BeatcraftNativeError error) implements Result<T> {}

    @SuppressWarnings("DeconstructionCanBeUsed") // mc 1.20.1-1.20.4 use java 17
    default T unwrap() throws BeatcraftNativeError {
        if (this instanceof Ok<T> ok) {
            return ok.value;
        } else {
            throw ((Err<T>)this).error;
        }
    }

    @SuppressWarnings("DeconstructionCanBeUsed") // mc 1.20.1-1.20.4 use java 17
    default @Nullable T ok() {
        if (this instanceof Ok<T> ok) {
            return ok.value;
        } else {
            return null;
        }
    }

}
