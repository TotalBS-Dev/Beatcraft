package com.beatcraft.interop;

import org.jetbrains.annotations.Nullable;

public sealed interface Result<T> {
    record Ok<T>(T value) implements Result<T> {}
    record Err<T>(BeatcraftNativeError error) implements Result<T> {}

    default T unwrap() throws BeatcraftNativeError {
        switch (this) {
            case Result.Ok<T>(T ok) -> {
                return ok;
            }
            case Result.Err<T>(var error) -> throw error;
        }
    }

    default @Nullable T ok() {
        switch (this) {
            case Result.Ok<T>(T ok) -> {
                return ok;
            }
            case Result.Err<T>(var ignored) -> {
                return null;
            }
        }
    }

}
