package com.beatcraft.render;

import java.nio.ByteBuffer;

public record DrawBatch(
    long meshId,
    BatchGroup group,
    ByteBuffer instances,
    int count
) {

}
