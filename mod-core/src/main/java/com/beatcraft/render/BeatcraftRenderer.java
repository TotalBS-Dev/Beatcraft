package com.beatcraft.render;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeatcraftRenderer {
    private static final RendererBackend<? extends RendererBackend.GpuMesh> backend;

    static final Long2ObjectOpenHashMap<RendererBackend.GpuMesh> meshes = new Long2ObjectOpenHashMap<>();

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

    public static @Nullable RendererBackend.GpuMesh getMesh(long id) {
        return meshes.get(id);
    }

    public static void registerMesh(long id, @NotNull RendererBackend.GpuMesh mesh) {
        meshes.put(id, mesh);
    }

    public static void removeMesh(long id) {
        meshes.remove(id);
    }

    public static void setup() {



        // TODO: load rust data and link ids to pipelines or other render objects.
    }

    public static FrameData collectFrame() {
        // TODO: query from rust.
        return null;
    }

}
