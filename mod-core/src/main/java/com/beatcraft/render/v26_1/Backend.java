//? if >=26.1 {
package com.beatcraft.render.v26_1;

import com.beatcraft.interop.mesh.MeshData;
import com.beatcraft.render.FrameData;
import com.beatcraft.render.RenderView;
import com.beatcraft.render.RendererBackend;

import java.util.List;

public class Backend implements RendererBackend<Backend.GpuMesh> {

    public static class GpuMesh implements RendererBackend.GpuMesh {

    }

    @Override
    public GpuMesh uploadMesh(MeshData mesh) {
        return null;
    }

    @Override
    public void setup() {

    }

    @Override
    public void beginFrame(FrameData frame) {

    }

    @Override
    public void drawBloomfog(RenderView view) {

    }

    @Override
    public void drawEnvironment(RenderView view) {

    }

    @Override
    public void drawBeatmapSolid(RenderView view) {

    }

    @Override
    public void drawArcs(RenderView view) {

    }

    @Override
    public void captureScene(RenderView view) {

    }

    @Override
    public void drawObstacles(RenderView view) {

    }

    @Override
    public void drawSabers(RenderView view, List<Object> sabers) {

    }

    @Override
    public void drawBloom(RenderView view) {

    }

    @Override
    public void endFrame() {

    }

    @Override
    public void close() throws Exception {

    }
}
//?}