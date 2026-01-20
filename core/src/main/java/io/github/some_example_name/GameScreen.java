package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import java.util.Random;

public class GameScreen implements Screen {

    private Main game;
    private SpriteBatch batch;

    private int screenWidth;
    private int screenHeight;
    private float spawnTimer = 0f;
    private float spawnInterval = 1.6f;
    private Random random = new Random();
    private float lastSpawnX = 0f;
    private float minGapMin = 55f;
    private float minGapMax = 120f;

    private Texture background;
    private Texture groundTexture;
    private Texture playerTexture;

    private Texture spikeTexture;
    private Texture blockTexture;

    private Texture restartButton;
    private Texture menuButton;
    private Texture pauseButton;
    private Texture resumeButton;

    private float pauseX, pauseY, pauseW, pauseH;

    private float groundHeight;
    private float groundSpeed;

    private Player player;
    private ObstacleSpawn obstacleSpawn;
    private BlockSpawn blockSpawn;

    private BitmapFont scoreFont;
    private int score;
    private float scoreTimer;

    private float restartX, restartY, restartW, restartH;
    private float menuX, menuY, menuW, menuH;
    private float groundX;

    private float blackoutTimer;

    private GameState state;

    public GameScreen(Main game) {
        this.game = game;
        this.batch = game.getBatch();

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        ThemeType theme = GameData.getTheme();

        if (theme == ThemeType.THEME_1) {
            background = new Texture("Backgrounds/background1.png");
            groundTexture = new Texture("Grounds/ground1.png");
        } else {
            background = new Texture("Backgrounds/background2.png");
            groundTexture = new Texture("Grounds/ground2.png");
        }
        playerTexture = new Texture("player.png");

        spikeTexture = new Texture("Obstacles/spike.png");
        blockTexture = new Texture("Obstacles/block.png");

        restartButton = new Texture("restart.png");
        menuButton = new Texture("menu.png");
        pauseButton = new Texture("pause.png");
        resumeButton = new Texture("resume.png");


        groundHeight = 90;
        groundSpeed = 300;
        groundX = 0;

        player = new Player(playerTexture, 150, groundHeight);

        obstacleSpawn = new ObstacleSpawn(spikeTexture, groundHeight);
        blockSpawn = new BlockSpawn(blockTexture, groundHeight);

        scoreFont = new BitmapFont();
        scoreFont.getData().setScale(2f);

        score = 0;
        scoreTimer = 0f;

        restartW = 420;
        restartH = 140;
        restartX = screenWidth / 2f - restartW / 2f;
        restartY = screenHeight / 2f + 30;

        menuW = 420;
        menuH = 140;
        menuX = screenWidth / 2f - menuW / 2f;
        menuY = screenHeight / 2f - 160;

        pauseW = 110;
        pauseH = 110;
        pauseX = screenWidth - pauseW - 25;
        pauseY = screenHeight - pauseH - 25;

        blackoutTimer = 0f;

        state = GameState.PLAYING;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        batch.draw(background, 0, 0, screenWidth, screenHeight);

        if (state == GameState.PLAYING) {
            updatePlaying(delta);
            drawPlaying();
        }

        if (state == GameState.PAUSED) {
            drawPlaying();
            drawPaused();
            handlePauseInput();
        }

        if (state == GameState.DEAD) {
            drawDead();
            handleDeadInput();
        }

        batch.end();
    }

    private void updatePlaying(float delta) {

        if (Gdx.input.justTouched()) {
            float tx = Gdx.input.getX();
            float ty = screenHeight - Gdx.input.getY();

            if (isTouchInside(tx, ty, pauseX, pauseY, pauseW, pauseH)) {
                state = GameState.PAUSED;
                return;
            }

            player.jump();
        }

        player.update(delta);

        scoreTimer += delta;
        if (scoreTimer >= 2f) {
            scoreTimer = 0f;
            score += 1;
        }
        groundX -= groundSpeed * delta;
        if (groundX <= -screenWidth) {
            groundX = 0;
        }

        for (int i = obstacleSpawn.getObstacles().size - 1; i >= 0; i--) {
            Obstacle o = obstacleSpawn.getObstacles().get(i);
            o.update(groundSpeed, delta);

            if (o.isOutOfScreen()) {
                obstacleSpawn.getObstacles().removeIndex(i);
            }
        }

        for (int i = blockSpawn.getBlocks().size - 1; i >= 0; i--) {
            BlockObstacle b = blockSpawn.getBlocks().get(i);
            b.update(groundSpeed, delta);

            if (b.isOutOfScreen()) {
                blockSpawn.getBlocks().removeIndex(i);
            }
        }

        spawnTimer += delta;

        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;

            float size = 80f;
            float x = screenWidth + 300;
            float y = groundHeight;

            float gap = minGapMin + random.nextFloat() * (minGapMax - minGapMin);
            if (x < lastSpawnX + gap) {
                x = lastSpawnX + gap;
            }

            int type = random.nextInt(2);

            boolean ok = false;
            while (!ok) {
                ok = true;

                for (Obstacle o : obstacleSpawn.getObstacles()) {
                    float ox = o.getX();
                    float ow = o.getSize();

                    if (x < ox + ow && x + size > ox) {
                        x = ox + ow + gap;
                        ok = false;
                        break;
                    }
                }
                for (BlockObstacle b : blockSpawn.getBlocks()) {
                    float bx = b.getX();
                    float bw = b.getSize();

                    if (x < bx + bw && x + size > bx) {
                        x = bx + bw + gap;
                        ok = false;
                        break;
                    }
                }
            }

            if (type == 0) {
                obstacleSpawn.getObstacles().add(new Obstacle(spikeTexture, x, y, size));
            } else {
                blockSpawn.getBlocks().add(new BlockObstacle(blockTexture, x, y, size));
            }

            lastSpawnX = x;

            spawnInterval = 1.0f + random.nextFloat() * 1.4f;
        }

        Rectangle playerRect = player.hitbox();

        for (Obstacle obstacle : obstacleSpawn.getObstacles()) {
            if (playerRect.overlaps(obstacle.getHitbox())) {
                die();
                return;
            }
        }

        for (BlockObstacle block : blockSpawn.getBlocks()) {
            Rectangle blockRect = block.getHitbox();

            if (playerRect.overlaps(blockRect)) {

                float blockTop = block.getY() + block.getSize();

                if (player.getVelocityY() <= 0 && player.getY() >= blockTop - 20f) {
                    player.landOn(blockTop);
                } else {
                    die();
                    return;
                }
            }
        }
    }
    private void handlePauseInput() {
        if (!Gdx.input.justTouched()) return;

        float x = Gdx.input.getX();
        float y = screenHeight - Gdx.input.getY();

        if (x >= restartX && x <= restartX + restartW && y >= restartY && y <= restartY + restartH) {
            state = GameState.PLAYING;
            return;
        }

        if (x >= menuX && x <= menuX + menuW && y >= menuY && y <= menuY + menuH) {
            game.setScreen(new MenuScreen(game));
            dispose();
        }
    }

    private void drawPlaying() {
        batch.draw(groundTexture, groundX, 0, screenWidth, groundHeight);
        batch.draw(groundTexture, groundX + screenWidth, 0, screenWidth, groundHeight);

        batch.draw(
            player.getTexture(),
            player.getX(), player.getY(),
            player.getW() / 2f, player.getH() / 2f,
            player.getW(), player.getH(),
            1f, 1f,
            player.getRotation(),
            0, 0,
            player.getTexture().getWidth(), player.getTexture().getHeight(),
            false, false
        );
        batch.draw(pauseButton, pauseX, pauseY, pauseW, pauseH);

        obstacleSpawn.draw(batch);
        blockSpawn.draw(batch);

        scoreFont.draw(batch, "Score: " + score, 30, screenHeight - 30);
    }

    private void drawDead() {
        drawKeepAspect(batch, restartButton, restartX, restartY, restartW, restartH);
        batch.draw(menuButton, menuX, menuY, menuW, menuH);

        scoreFont.draw(batch, "Score: " + score, 30, screenHeight - 30);
    }

    private void handleDeadInput() {
        if (!Gdx.input.justTouched()) return;

        float x = Gdx.input.getX();
        float y = screenHeight - Gdx.input.getY();

        if (x >= restartX && x <= restartX + restartW && y >= restartY && y <= restartY + restartH) {
            restartGame();
            return;
        }

        if (x >= menuX && x <= menuX + menuW && y >= menuY && y <= menuY + menuH) {
            game.setScreen(new MenuScreen(game));
            restartGame();
        }
    }

    private void die() {
        state = GameState.DEAD;
        player.kill();

        GameData.setBestScore(score);
    }

    private void restartGame() {
        state = GameState.PLAYING;

        blackoutTimer = 0f;

        score = 0;
        scoreTimer = 0f;

        player = new Player(playerTexture, 150, groundHeight);

        obstacleSpawn.reset();
        blockSpawn.reset();
        spawnTimer = 0f;
        spawnInterval = 1.6f;
        lastSpawnX = 0f;
    }

    private boolean isTouchInside(float tx, float ty, float x, float y, float w, float h) {
        return tx >= x && tx <= x + w && ty >= y && ty <= y + h;
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;

        float x = Gdx.input.getX();
        float y = screenHeight - Gdx.input.getY();

        if (state == GameState.PLAYING) {
            if (x >= pauseX && x <= pauseX + pauseW && y >= pauseY && y <= pauseY + pauseH) {
                state = GameState.PAUSED;
                return;
            }

            player.jump();
        }
    }

    private void drawPaused() {
        drawKeepAspect(batch, resumeButton, restartX, restartY, restartW, restartH);
        drawKeepAspect(batch, menuButton, menuX, menuY, menuW, menuH);

        scoreFont.draw(batch, "PAUSED", screenWidth / 2f - 70, screenHeight / 2f + 220);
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

    @Override
    public void show() {
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        background.dispose();
        groundTexture.dispose();
        playerTexture.dispose();
        spikeTexture.dispose();
        blockTexture.dispose();
        restartButton.dispose();
        menuButton.dispose();
        scoreFont.dispose();
        pauseButton.dispose();
        resumeButton.dispose();
    }
}
