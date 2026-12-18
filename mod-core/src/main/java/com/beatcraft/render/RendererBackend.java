package com.beatcraft.render;

import com.beatcraft.interop.mesh.MeshData;

import java.util.List;

public interface RendererBackend<M extends RendererBackend.GpuMesh> extends AutoCloseable {

    interface GpuMesh {

    }

    M uploadMesh(MeshData mesh);


    void setup();

    void beginFrame(FrameData frame);

    void drawBloomfog(RenderView view);
    void drawEnvironment(RenderView view);
    void drawBeatmapSolid(RenderView view);
    void drawArcs(RenderView view);
    void captureScene(RenderView view);
    void drawObstacles(RenderView view);
    void drawSabers(RenderView view, List<Object> sabers);
    void drawBloom(RenderView view);

    void endFrame();

    @Override
    void close() throws Exception;
}
