package com.beatcraft.interop.data;

import com.beatcraft.interop.Result;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

import java.nio.file.Path;

/// Represents a V2 or V4 Info JSON file.
public final class Info {
    @SuppressWarnings({"unused", "FieldMayBeFinal"})
    private long handle;


    /// For backwards-compatibility/debug usage.
    public static native Result<Info> loadFromFolder(Path path);
    // /// For directly reading a zip archive without having to manually extract beforehand.
    // public static native Result<Info> loadFromZip(Path path);

    /// This can return:
    /// 0 : if the object is invalid.
    /// 2 : if the Info is V2.
    /// 4 : if the Info is V4.
    public native @Range(from = 0, to = 4) int getVersion();

    /// This may be null if the object is invalid.
    public native String getSongTitle();

    /// This may be null if the object is invalid.
    public native String getSongSubTitle();

    /// This may be null if the object is invalid.
    public native String getSongAuthor();

    /// Returns NaN if rhe object is invalid.
    public native float getBpm();

    /// For V2 info this returns the main audio file name.
    /// This may be null if the object is invalid.
    public native String getPreviewFilename();

    /// This may be null if the object is invalid.
    public native String getCoverImageFilename();

    /// Returns the MapCharacteristic display names in order of:
    /// `Standard`,
    /// `NoArrows`,
    /// `OneSaber`,
    /// `360Degree`,
    /// `90Degree`
    /// `Legacy`,
    /// `Lawless`,
    /// `Lightshow`,
    /// `[any unknown]`
    public native String[] getSortedSetNames();

    /// Returns the MapDifficulty display names of the given set in order of:
    /// `Easy`,
    /// `Normal`,
    /// `Hard`,
    /// `Expert`,
    /// `Expert+`,
    /// `[any unknown]`
    public native String[] getSortedDifficultyNames(String set);

    /// May return null if the object is invalid, or if the set or difficulty do not exist.
    public native @Nullable BeatmapDifficultyInfo getDifficultyInfo(String set, String diff);

}
