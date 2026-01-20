package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public class Player {
    private Texture texture;
    private float x, y;
    private float w, h;

    private float velocityY;
    private float gravity = -1600f;
    private float jumpPower = 780f;

    private float groundY;
    private boolean dead;
    private float rotation;
    private float rotationSpeed = 450f;
    private boolean onGround;

public Player(Texture texture, float startX, float groundHeight) {
        this.texture = texture;
        this.x = startX;
        this.w = 80;
        this.h = 80;

        this.groundY = groundHeight;
        this.y = groundHeight;

        this.dead = false;
        this.velocityY = 0;
        rotation = 0f;
        onGround = true;
    }

    public void update(float delta) {
        if (dead) return;

        onGround = false;

        velocityY += gravity * delta;
        y += velocityY * delta;

        if (y <= groundY) {
            y = groundY;
            velocityY = 0;
            onGround = true;
        }

        if (!onGround) {
            rotation += rotationSpeed * delta;
        } else {
            rotation = 0f;
        }
    }

    public void jump() {
        if (dead) return;

        if (onGround) {
            velocityY = jumpPower;
            onGround = false;
        }
    }

    public float getVelocityY()
    {
        return velocityY;
    }

    public void landOn(float platformTopY)
    {
        y = platformTopY;
        velocityY = 0;
        onGround = true;
    }
    public float getBottom()
    {
        return y;
    }

    public float getRotation()
    {
        return rotation;
    }

    public Rectangle hitbox() {
        return new Rectangle(x, y, w, h);
    }

    public void kill() {
        dead = true;
    }

    public boolean isDead() {
        return dead;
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

    public float getW() {
        return w;
    }

    public float getH() {
        return h;
    }
}
