package com.beatcraft.render;

import com.beatcraft.interop.mesh.MeshData;

import java.nio.ByteBuffer;

public record DrawBatch(
    MeshData mesh,
    BatchGroup group,
    ByteBuffer instances,
    int count
) {

}
