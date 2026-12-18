package com.beatcraft.interop.mesh;

import com.beatcraft.interop.Result;

import java.nio.ByteBuffer;
import java.nio.file.Path;

public class MeshData {
    protected enum MeshComponent {
        POSITION_US,
        NORMAL_VS,
        MATERIALS,
        BILLBOARDS,
    }

    @SuppressWarnings({"unused", "FieldMayBeFinal"})
    private long handle;

    /// Loads a LightMesh JSON into a MeshData, which holds vertices, normals,
    /// and UVs
    public static native Result<MeshData> loadMesh(String json);

    private native ByteBuffer view(MeshComponent component);

    public ByteBuffer getPositionUs() {
        return view(MeshComponent.POSITION_US);
    }
    public ByteBuffer getNormalVs() {
        return view(MeshComponent.NORMAL_VS);
    }
    public ByteBuffer getMaterialData() {
        return view(MeshComponent.MATERIALS);
    }
    public ByteBuffer getBillboards() {
        return view(MeshComponent.BILLBOARDS);
    }

}
