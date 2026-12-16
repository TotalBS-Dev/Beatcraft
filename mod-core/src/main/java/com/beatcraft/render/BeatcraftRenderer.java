package com.beatcraft.render;

public class BeatcraftRenderer {
    private static final RendererBackend backend;

    static {
        //? if >= 26.1 {
        backend = new com.beatcraft.render.v26_1.Backend();
        //?} elif >=1.21.9 {
        /*backend = new com.beatcraft.render.v1_21_9.Backend();
        *///?} elif >=1.21.5 {
        /*backend = new com.beatcraft.render.v1_21_5.Backend();
        *///?} else {
        /*backend = new com.beatcraft.render.v1_21_1.Backend();
        *///?}
    }

    public static void setup() {
        // TODO: load rust data and link ids to pipelines or other render objects.
    }

    public static FrameData collectFrame() {
        // TODO: query from rust.
        return null;
    }

}
