package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class PlatformObstacle {

    private Texture texture;
    private float x, y;
    private float width, height;

    private Rectangle topHitbox;

    public PlatformObstacle(Texture texture, float x, float y, float width, float height) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        topHitbox = new Rectangle(x, y + height - 10f, width, 12f);
    }

    public void update(float speed, float delta) {
        x -= speed * delta;
        topHitbox.setPosition(x, y + height - 10f);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
    }

    public Rectangle getTopHitbox() {
        return topHitbox;
    }

    public boolean isOutOfScreen() {
        return x + width < 0;
    }
}
