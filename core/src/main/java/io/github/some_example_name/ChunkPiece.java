package io.github.some_example_name;

public class ChunkPiece {
    public enum Type {
        SPIKE,
        BLOCK,
        PLATFORM
    }

    public Type type;
    public float offsetX;
    public float offsetY;
    public float size;

    public ChunkPiece(Type type, float offsetX, float offsetY, float size) {
        this.type = type;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.size = size;
    }
}
