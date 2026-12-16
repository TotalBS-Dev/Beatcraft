package com.beatcraft.interop.data;

public record BeatmapDifficultyInfo(
    long infoHandle,
    String beatmapFilename,
    String lightshowFilename,
    int environmentNameIndex,
    int colorSchemeIndex,
    float njs,
    float njsOffset
) {



}
