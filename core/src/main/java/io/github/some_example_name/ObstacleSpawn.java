package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class ObstacleSpawn {
    private Array<Obstacle> obstacles;
    private Texture spikeTexture;
    private float groundHeight;

    private float spawnTimer;
    private float spawnInterval;

    private Random random;

    public ObstacleSpawn(Texture spikeTexture, float groundHeight) {
        this.spikeTexture = spikeTexture;
        this.groundHeight = groundHeight;

        obstacles = new Array<>();
        random = new Random();

        spawnTimer = 0f;
        spawnInterval = 1.5f;
    }

    public void update(float speed, float delta, int screenWidth) {
        spawnTimer += delta;

        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;

            float size = 80f;
            float x = screenWidth + 300;
            float y = groundHeight;

            obstacles.add(new Obstacle(spikeTexture, x, y, size));

            spawnInterval = 1.5f + random.nextFloat() * 1.5f;
        }

        for (int i = obstacles.size - 1; i >= 0; i--) {
            Obstacle o = obstacles.get(i);
            o.update(speed, delta);

            if (o.isOutOfScreen()) {
                obstacles.removeIndex(i);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (Obstacle o : obstacles) {
            batch.draw(o.getTexture(), o.getX(), o.getY(), o.getSize(), o.getSize());
        }
    }

    public Array<Obstacle> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
        spawnTimer = 0f;
        spawnInterval = 1.5f;
    }
}
