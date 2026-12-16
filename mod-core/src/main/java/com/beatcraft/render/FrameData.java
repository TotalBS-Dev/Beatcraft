package com.beatcraft.render;

import java.util.List;

public class FrameData implements AutoCloseable {

    @SuppressWarnings({"unused", "FieldMayBeFinal"})
    private long handle;

    public native List<DrawBatch> batches();



    private native void destroy();
    @Override
    public void close() throws Exception {
        destroy();
    }
}
