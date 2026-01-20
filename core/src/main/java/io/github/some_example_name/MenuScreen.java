package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MenuScreen implements Screen {

    private Main game;
    private SpriteBatch batch;

    private Texture background;
    private Texture playButton;

    private float screenWidth, screenHeight;
    private float playX, playY, playW, playH;
    private Texture exitButton;
    private float exitX, exitY, exitW, exitH;
    private float trophyX, trophyY, trophySize;

    private BitmapFont font;

    private Texture trophyBronze;
    private Texture trophySilver;
    private Texture trophyGold;
    private Texture themeButton;
    private float themeX, themeY, themeW, themeH;

    public MenuScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = game.getBatch();

        background = new Texture("Backgrounds/background1.png");
        playButton = new Texture("play.png");
        exitButton = new Texture("exit.png");
        trophyBronze = new Texture("trophies/bronze.png");
        trophySilver = new Texture("trophies/silver.png");
        trophyGold = new Texture("trophies/gold.png");
        themeButton = new Texture("theme.png");

        themeW = 400;
        themeH = 200;
        themeX = screenWidth / 2f - themeW / 2f;
        themeY = screenHeight - themeH - 25;

        font = new BitmapFont();
        font.getData().setScale(2f);

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        playW = 400;
        playH = 150;
        playX = screenWidth / 2f - playW / 2f;
        playY = screenHeight / 2f - playH / 2f;

        exitW = 400;
        exitH = 150;
        exitX = screenWidth / 2f - exitW / 2f;
        exitY = playY - 190;

        trophySize = 90;
        trophyX = 20;
        trophyY = screenHeight - 140;
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;

        float x = Gdx.input.getX();
        float y = screenHeight - Gdx.input.getY();

        if (x >= playX && x <= playX + playW && y >= playY && y <= playY + playH) {
            game.setScreen(new GameScreen(game));
            dispose();
            return;
        }

        if (x >= exitX && x <= exitX + exitW && y >= exitY && y <= exitY + exitH) {
            Gdx.app.exit();
            return;
        }

        if (x >= themeX && x <= themeX + themeW && y >= themeY && y <= themeY + themeH) {

            ThemeType cur = GameData.getTheme();
            ThemeType next = (cur == ThemeType.THEME_1) ? ThemeType.THEME_2 : ThemeType.THEME_1;

            GameData.setTheme(next);

            background.dispose();
            if (next == ThemeType.THEME_1) {
                background = new Texture("Backgrounds/background1.png");
            } else {
                background = new Texture("Backgrounds/background2.png");
            }

            return;
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        handleInput();

        batch.begin();

        batch.draw(background, 0, 0, screenWidth, screenHeight);

        int best = GameData.getBestScore();
        font.draw(batch, "Best: " + best, 20, screenHeight - 20);
        Texture trophy = null;
        if (best >= 100) trophy = trophyGold;
        else if (best >= 50) trophy = trophySilver;
        else if (best >= 5) trophy = trophyBronze;

        if (trophy != null) {
            batch.draw(trophy, trophyX, trophyY, trophySize, trophySize);
        }
        font.draw(batch, "THEME BTN", themeX + 10, themeY + themeH - 10);
        drawKeepAspect(batch, playButton, playX, playY, playW, playH);
        drawKeepAspect(batch, exitButton, exitX, exitY, exitW, exitH);
        batch.draw(themeButton, themeX, themeY, themeW, themeH);
        batch.end();
    }
    private void drawKeepAspect(SpriteBatch batch, Texture tex,
                                float x, float y, float targetW, float targetH) {

        float texW = tex.getWidth();
        float texH = tex.getHeight();

        float scale = Math.min(targetW / texW, targetH / texH);

        float drawW = texW * scale;
        float drawH = texH * scale;

        float drawX = x + (targetW - drawW) / 2f;
        float drawY = y + (targetH - drawH) / 2f;

        batch.draw(tex, drawX, drawY, drawW, drawH);
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        playButton.dispose();
        exitButton.dispose();
        font.dispose();
        trophyBronze.dispose();
        trophyGold.dispose();
        trophySilver.dispose();
        themeButton.dispose();
    }
}
