package com.beatcraft.render;

import org.joml.Matrix4fc;

public record RenderView(
    Matrix4fc view,
    Matrix4fc projection,
    int width,
    int height
) {

}
