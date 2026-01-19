package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class GameScreen implements Screen {

    private Main game;
    private SpriteBatch batch;

    private int screenWidth;
    private int screenHeight;

    private Texture background;
    private Texture groundTexture;
    private Texture playerTexture;

    private Texture spikeTexture;
    private Texture blockTexture;

    private Texture restartButton;
    private Texture menuButton;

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

    private float blackoutTimer;

    private GameState state;

    public GameScreen(Main game) {
        this.game = game;
        this.batch = game.getBatch();

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        background = new Texture("Backgrounds/background1.png");
        groundTexture = new Texture("Grounds/ground.png");
        playerTexture = new Texture("player.png");

        spikeTexture = new Texture("Obstacles/spike.png");
        blockTexture = new Texture("Obstacles/block.png");

        restartButton = new Texture("restart.png");
        menuButton = new Texture("play.png");

        groundHeight = 90;
        groundSpeed = 500;

        player = new Player(playerTexture, 150, groundHeight, groundHeight);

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

        if (state == GameState.DEAD) {
            drawDead();
            handleDeadInput();
        }

        batch.end();
    }

    private void updatePlaying(float delta) {
        if (Gdx.input.justTouched()) {
            player.jump();
        }

        player.update(delta);

        scoreTimer += delta;
        if (scoreTimer >= 2f) {
            scoreTimer = 0f;
            score += 1;
        }

        obstacleSpawn.update(groundSpeed, delta, screenWidth);
        blockSpawn.update(groundSpeed, delta);

        Rectangle playerRect = player.hitbox();

        for (Obstacle obstacle : obstacleSpawn.getObstacles()) {
            for (Rectangle r : obstacle.getHitboxes()) {
                if (playerRect.overlaps(r)) {
                    die();
                    return;
                }
            }
        }

        for (BlockObstacle block : blockSpawn.getBlocks()) {
            if (playerRect.overlaps(block.getHitbox())) {
                die();
                return;
            }
        }
    }

    private void drawPlaying() {
        batch.draw(groundTexture, 0, 0, screenWidth, groundHeight);

        batch.draw(player.getTexture(), player.getX(), player.getY(), player.getW(), player.getH());

        obstacleSpawn.draw(batch);
        blockSpawn.draw(batch);

        scoreFont.draw(batch, "Score: " + score, 30, screenHeight - 30);
    }

    private void drawDead() {
        batch.draw(restartButton, restartX, restartY, restartW, restartH);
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
            restartGame();
        }
    }

    private void die() {
        state = GameState.DEAD;
        player.kill();
    }

    private void restartGame() {
        state = GameState.PLAYING;

        blackoutTimer = 0f;

        score = 0;
        scoreTimer = 0f;

        player = new Player(playerTexture, 150, groundHeight, groundHeight);

        obstacleSpawn.reset();
        blockSpawn.reset();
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
    }
}
