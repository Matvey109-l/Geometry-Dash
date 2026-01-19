package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MenuScreen implements Screen {

    private Main game;
    private SpriteBatch batch;

    private Texture background;
    private Texture playButton;

    private float screenWidth, screenHeight;
    private float playX, playY, playW, playH;

    public MenuScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        background = new Texture("Backgrounds/background1.png");
        playButton = new Texture("play.png");

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        playW = 400;
        playH = 150;
        playX = screenWidth / 2f - playW / 2f;
        playY = screenHeight / 2f - playH / 2f;
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;

        float x = Gdx.input.getX();
        float y = screenHeight - Gdx.input.getY();

        if (x >= playX && x <= playX + playW && y >= playY && y <= playY + playH) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handleInput();

        batch.begin();
        batch.draw(background, 0, 0, screenWidth, screenHeight);
        batch.draw(playButton, playX, playY, playW, playH);
        batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        background.dispose();
        playButton.dispose();
    }
}
