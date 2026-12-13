package com.beatcraft.interop;

import org.jetbrains.annotations.Nullable;

public sealed interface Result<T> {
    record Ok<T>(T value) implements Result<T> {}
    record Err<T>(BeatcraftNativeError error) implements Result<T> {}

    /// Converts the Result to the Ok value or throws an error.
    default T unwrap() throws BeatcraftNativeError {
        switch (this) {
            case Result.Ok<T>(T value) -> {
                return value;
            }
            case Result.Err(var err) -> throw err;
        }
    }

    /// Returns the Ok value or null if it was an error.
    default @Nullable T ok() {
        switch (this) {
            case Result.Ok<T>(T value) -> {
                return value;
            }
            case Result.Err(var ignoredErr) -> {
                return null;
            }
        }
    }

}
