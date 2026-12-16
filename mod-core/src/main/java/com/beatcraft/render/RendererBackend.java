package com.beatcraft.render;

import java.util.List;

public interface RendererBackend extends AutoCloseable {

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
