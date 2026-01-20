package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class BlockSpawn {
    private Array<BlockObstacle> blocks;
    private Texture blockTexture;
    private float groundHeight;

    private float spawnTimer;
    private float spawnInterval;

    private Random random;

    public BlockSpawn(Texture blockTexture, float groundHeight) {
        this.blockTexture = blockTexture;
        this.groundHeight = groundHeight;

        blocks = new Array<>();
        random = new Random();

        spawnTimer = random.nextFloat() * spawnInterval;
        spawnInterval = 1.5f + random.nextFloat() * 2.5f;
    }

    public void update(float speed, float delta) {
        spawnTimer += delta;

        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;

            float size = 80f;
            float x = Gdx.graphics.getWidth() + 300;
            float y = groundHeight;

            blocks.add(new BlockObstacle(blockTexture, x, y, size));

            spawnInterval = 2.0f + random.nextFloat() * 2.5f;
        }

        for (int i = blocks.size - 1; i >= 0; i--) {
            BlockObstacle b = blocks.get(i);
            b.update(speed, delta);

            if (b.isOutOfScreen()) {
                blocks.removeIndex(i);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (BlockObstacle b : blocks) {
            batch.draw(b.getTexture(), b.getX(), b.getY(), b.getSize(), b.getSize());
        }
    }

    public void moveOnly(float speed, float delta) {
        for (int i = blocks.size - 1; i >= 0; i--) {
            BlockObstacle b = blocks.get(i);
            b.update(speed, delta);

            if (b.isOutOfScreen()) {
                blocks.removeIndex(i);
            }
        }
    }

    public Array<BlockObstacle> getBlocks() {
        return blocks;
    }

    public void reset() {
        blocks.clear();
        spawnTimer = 0f;
        spawnInterval = 1.5f + random.nextFloat() * 2.5f;
    }
}
