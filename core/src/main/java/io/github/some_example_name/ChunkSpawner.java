package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class ChunkSpawner {
    private Texture spikeTexture;
    private Texture blockTexture;

    private Array<Obstacle> spawnedObstacles;
    private Array<Chunk> chunks;

    private Random random;

    private float spawnTimer;
    private float spawnInterval;

    private float groundHeight;

    public ChunkSpawner(Texture spikeTexture, Texture blockTexture, float groundHeight) {
        this.spikeTexture = spikeTexture;
        this.blockTexture = blockTexture;
        this.groundHeight = groundHeight;

        this.spawnedObstacles = new Array<>();
        this.chunks = new Array<>();
        this.random = new Random();

        this.spawnTimer = 0f;
        this.spawnInterval = 2.0f;

        createChunks();
    }

    private void createChunks() {
        Chunk chunk1 = new Chunk()
            .add(new ChunkPiece(ChunkPiece.Type.SPIKE, 0, 0, 64))
            .add(new ChunkPiece(ChunkPiece.Type.BLOCK, 200, 0, 96));

        Chunk chunk2 = new Chunk()
            .add(new ChunkPiece(ChunkPiece.Type.BLOCK, 0, 0, 96))
            .add(new ChunkPiece(ChunkPiece.Type.SPIKE, 250, 0, 64));

        Chunk chunk3 = new Chunk()
            .add(new ChunkPiece(ChunkPiece.Type.SPIKE, 0, 0, 64))
            .add(new ChunkPiece(ChunkPiece.Type.SPIKE, 150, 0, 64))
            .add(new ChunkPiece(ChunkPiece.Type.BLOCK, 350, 0, 96));

        chunks.add(chunk1);
        chunks.add(chunk2);
        chunks.add(chunk3);
    }

    public void update(float speed, float delta) {
        spawnTimer += delta;

        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;

            float startX = Gdx.graphics.getWidth() + 300;
            Chunk randomChunk = chunks.get(random.nextInt(chunks.size));

            for (ChunkPiece piece : randomChunk.pieces) {
                float x = startX + piece.offsetX;
                float y = groundHeight + piece.offsetY;

                if (piece.type == ChunkPiece.Type.SPIKE) {
                    spawnedObstacles.add(new Obstacle(spikeTexture, x, y, piece.size));
                } else if (piece.type == ChunkPiece.Type.BLOCK) {
                    spawnedObstacles.add(new Obstacle(blockTexture, x, y, piece.size));
                }
            }

            spawnInterval = 2.0f + random.nextFloat() * 2.0f;
        }

        for (int i = spawnedObstacles.size - 1; i >= 0; i--) {
            Obstacle o = spawnedObstacles.get(i);
            o.update(speed, delta);

            if (o.isOutOfScreen()) {
                spawnedObstacles.removeIndex(i);
            }
        }
    }

    public void draw(com.badlogic.gdx.graphics.g2d.SpriteBatch batch) {
        for (Obstacle o : spawnedObstacles) {
            o.draw(batch);
        }
    }

    public Array<Obstacle> getSpawnedObstacles() {
        return spawnedObstacles;
    }

    public void clear() {
        spawnedObstacles.clear();
        spawnTimer = 0f;
    }
}
