package io.github.some_example_name;

import com.badlogic.gdx.utils.Array;

public class Chunk {
    public Array<ChunkPiece> pieces;

    public Chunk() {
        pieces = new Array<>();
    }

    public Chunk add(ChunkPiece piece) {
        pieces.add(piece);
        return this;
    }
}
