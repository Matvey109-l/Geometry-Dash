package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Obstacle {
    private Texture texture;
    private float x, y;
    private float size;

    public Obstacle(Texture texture, float x, float y, float size) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.size = size;
    }
    public void draw(SpriteBatch batch)
    {
        batch.draw(texture, x, y, size, size);
    }

    public void update(float speed, float delta) {
        x -= speed * delta;
    }

    public boolean isOutOfScreen() {
        return x + size < 0;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, size, size);
    }

    public Texture getTexture() {
        return texture;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getSize() {
        return size;
    }
}
