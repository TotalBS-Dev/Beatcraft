package com.beatcraft.render;

public class BeatcraftRenderer {
    private static final RendererBackend backend;

    static {
        //?if >=1.21.9 {
        /*backend = new com.beatcraft.render.v1_21_9.Backend();
        *///?} elif >=1.21.5 {
        /*backend = new com.beatcraft.render.v1_21_5.Backend();
        *///?} elif >= 1.21 {
        backend = new com.beatcraft.render.v1_21_1.Backend();
        //?} else {
        /*backend = new com.beatcraft.render.v1_20_X.Backend();
        *///?}
    }

}
