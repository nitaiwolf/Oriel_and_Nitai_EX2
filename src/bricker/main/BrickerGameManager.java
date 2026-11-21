package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.brick_strategies.BrickStrategyFactory;
import bricker.brick_strategies.CollisionStrategy;
import bricker.gameobjects.*;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Bricker game: creates all game objects, keeps track of lives and bricks,
 * and ends the game with a win (no bricks left) or a loss (no lives left).
 */
public class BrickerGameManager extends GameManager {
    private static final Vector2 WINDOW_DIMENSIONS = new Vector2(700, 500);
    private static final int BORDER_WIDTH = 10;
    private static final Renderable BORDER_RENDERABLE =
            new RectangleRenderable(new Color(24, 90, 50));
    private static final int PADDLE_HEIGHT = 20;
    private static final int PADDLE_WIDTH = 100;
    private static final int PADDLE_DISTANCE_FROM_BOTTOM = 30;
    private static final int BALL_RADIUS = 20;
    private static final float BALL_SPEED = 300;
    private static final float PUCK_SIZE_FACTOR = 0.75f;
    private static final int BRICK_WIDTH = 80;
    private static final int BRICK_HEIGHT = 20;
    private static final int BRICK_GAP = 3;
    private static final int DEFAULT_BRICK_ROWS = 7;
    private static final int DEFAULT_BRICKS_PER_ROW = 8;
    private static final int INITIAL_LIVES = 3;
    private static final int MAX_LIVES = 4;
    private static final int HEART_SIZE = 20;
    private static final int LIFE_COUNTERS_DISTANCE_FROM_BOTTOM = 30;
    private static final int NUMERIC_COUNTER_OFFSET = 5;
    private static final int GRAPHIC_COUNTER_OFFSET = 30;

    private final int brickRows;
    private final int bricksPerRow;
    private final List<LifeObserver> lifeObservers = new ArrayList<>();
    private final Random random = new Random();
    private Ball ball;
    private Paddle mainPaddle;
    private Vector2 windowDimensions;
    private WindowController windowController;
    private BrickStrategyFactory strategyFactory;
    private Brick[][] bricksGrid;
    private Counter bricksCounter;
    private Counter activeExtraPaddles;
    private int lives;
    private boolean winPending;

    /**
     * Creates a game with a chosen brick grid.
     *
     * @param windowTitle      The window's title.
     * @param windowDimensions The window's width and height.
     * @param bricksPerRow     The number of bricks in each row.
     * @param brickRows        The number of brick rows.
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions,
                              int bricksPerRow, int brickRows) {
        super(windowTitle, windowDimensions);
        this.bricksPerRow = bricksPerRow;
        this.brickRows = brickRows;
    }

    /**
     * Creates a game with the default brick grid (8 bricks per row, 7 rows).
     *
     * @param windowTitle      The window's title.
     * @param windowDimensions The window's width and height.
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        this(windowTitle, windowDimensions, DEFAULT_BRICKS_PER_ROW, DEFAULT_BRICK_ROWS);
    }

    /**
     * Creates all game objects. Runs at the start of every game, including "Play again".
     *
     * @param imageReader      Reads images.
     * @param soundReader      Reads sounds.
     * @param inputListener    Reads keyboard input.
     * @param windowController Controls the window.
     */
    @Override
    public void initializeGame(ImageReader imageReader,
                               SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowController = windowController;
        windowDimensions = windowController.getWindowDimensions();

        lives = INITIAL_LIVES;
        winPending = false;
        lifeObservers.clear();
        bricksCounter = new Counter(0);
        activeExtraPaddles = new Counter(0);
        bricksGrid = new Brick[brickRows][bricksPerRow];

        createBall(imageReader, soundReader);
        createPaddle(imageReader, inputListener);
        // Needs the main paddle (for falling hearts), and must run before createBricks.
        createStrategyFactory(imageReader, soundReader, inputListener);
        createBorders();
        createBackground(imageReader);
        createBricks(imageReader);
        createLifeCounters(imageReader);
    }

    /**
     * Moves all objects, then checks whether the game was won or lost.
     *
     * @param deltaTime The time since the last frame, in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameEnd();
    }

    /**
     * Changes the number of lives (never above the maximum) and updates the displays.
     *
     * @param delta The change in lives, e.g. -1 when the ball falls or +1 for a caught heart.
     */
    public void updateLives(int delta) {
        int newLives = Math.min(lives + delta, MAX_LIVES);
        if (newLives == lives) {
            return;
        }
        lives = newLives;
        for (LifeObserver observer : lifeObservers) {
            observer.onLifeChanged(lives);
        }
    }

    private void checkForGameEnd() {
        String prompt = "";
        if (bricksCounter.value() <= 0) {
            // Wait one frame, so the last brick disappears from the screen before the dialog.
            if (!winPending) {
                winPending = true;
                return;
            }
            prompt = "You win! Play again?";
        } else if (ball.getCenter().y() > windowDimensions.y()) {
            updateLives(-1);
            if (lives > 0) {
                resetBall();
            } else {
                prompt = "You Lose! Play again?";
            }
        }
        if (!prompt.isEmpty()) {
            if (windowController.openYesNoDialog(prompt)) {
                windowController.resetGame();
            } else {
                windowController.closeWindow();
            }
        }
    }

    private void createBall(ImageReader imageReader, SoundReader soundReader) {
        Renderable ballImage = imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        ball = new Ball(
                Vector2.ZERO, new Vector2(BALL_RADIUS, BALL_RADIUS), ballImage, collisionSound);
        gameObjects().addGameObject(ball);
        resetBall();
    }

    private void resetBall() {
        ball.setCenter(windowDimensions.mult(0.5f));
        float ballVelX = random.nextBoolean() ? BALL_SPEED : -BALL_SPEED;
        float ballVelY = random.nextBoolean() ? BALL_SPEED : -BALL_SPEED;
        ball.setVelocity(new Vector2(ballVelX, ballVelY));
    }

    private void createPaddle(ImageReader imageReader, UserInputListener inputListener) {
        Renderable paddleImage = imageReader.readImage("assets/paddle.png", true);
        mainPaddle = new Paddle(
                Vector2.ZERO,
                new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                paddleImage,
                inputListener,
                BORDER_WIDTH,
                windowDimensions.x() - BORDER_WIDTH);
        mainPaddle.setCenter(new Vector2(
                windowDimensions.x() / 2,
                windowDimensions.y() - PADDLE_DISTANCE_FROM_BOTTOM));
        gameObjects().addGameObject(mainPaddle);
    }

    private void createBorders() {
        // left
        gameObjects().addGameObject(new GameObject(
                Vector2.ZERO,
                new Vector2(BORDER_WIDTH, windowDimensions.y()),
                BORDER_RENDERABLE), Layer.STATIC_OBJECTS);
        // right
        gameObjects().addGameObject(new GameObject(
                new Vector2(windowDimensions.x() - BORDER_WIDTH, 0),
                new Vector2(BORDER_WIDTH, windowDimensions.y()),
                BORDER_RENDERABLE), Layer.STATIC_OBJECTS);
        // top
        gameObjects().addGameObject(new GameObject(
                Vector2.ZERO,
                new Vector2(windowDimensions.x(), BORDER_WIDTH),
                BORDER_RENDERABLE), Layer.STATIC_OBJECTS);
    }

    private void createBackground(ImageReader imageReader) {
        Renderable backgroundImage = imageReader.readImage(
                "assets/DARK_BG2_small.jpeg", false);
        GameObject background = new GameObject(
                Vector2.ZERO, windowDimensions, backgroundImage);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }

    private void createStrategyFactory(ImageReader imageReader, SoundReader soundReader,
                                       UserInputListener inputListener) {
        Sound brickRemovedSound = soundReader.readSound("assets/Bubble5_4.wav");
        CollisionStrategy basicStrategy = new BasicCollisionStrategy(
                gameObjects(), bricksCounter, brickRemovedSound);
        strategyFactory = new BrickStrategyFactory(
                basicStrategy,
                gameObjects(),
                imageReader.readImage("assets/mockBall.png", true),
                soundReader.readSound("assets/blop.wav"),
                new Vector2(BALL_RADIUS, BALL_RADIUS).mult(PUCK_SIZE_FACTOR),
                BALL_SPEED,
                windowDimensions.y(),
                imageReader.readImage("assets/paddle.png", true),
                inputListener,
                activeExtraPaddles,
                windowDimensions.mult(0.5f),
                new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                new Vector2(BORDER_WIDTH, windowDimensions.x() - BORDER_WIDTH),
                bricksGrid,
                soundReader.readSound("assets/explosion.wav"),
                imageReader.readImage("assets/heart.png", true),
                new Vector2(HEART_SIZE, HEART_SIZE),
                mainPaddle,
                this::updateLives);
    }

    private void createBricks(ImageReader imageReader) {
        Renderable brickImage = imageReader.readImage("assets/brick.png", false);

        // Each row spans from the left wall to the right wall; the leftover space is split
        // equally between the gaps. Bricks shrink only if they don't fit with BRICK_GAP.
        float innerWidth = windowDimensions.x() - 2 * BORDER_WIDTH;
        float brickWidth = Math.min(BRICK_WIDTH,
                (innerWidth - (bricksPerRow - 1) * BRICK_GAP) / bricksPerRow);
        float horizontalGap = 0;
        float firstBrickX = BORDER_WIDTH + (innerWidth - brickWidth) / 2; // single brick: centered
        if (bricksPerRow > 1) {
            horizontalGap = (innerWidth - bricksPerRow * brickWidth) / (bricksPerRow - 1);
            firstBrickX = BORDER_WIDTH;
        }

        for (int row = 0; row < brickRows; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                float x = firstBrickX + col * (brickWidth + horizontalGap);
                float y = BORDER_WIDTH + row * (BRICK_HEIGHT + BRICK_GAP);
                Brick brick = new Brick(
                        new Vector2(x, y),
                        new Vector2(brickWidth, BRICK_HEIGHT),
                        brickImage,
                        strategyFactory.getStrategy(),
                        row,
                        col);
                gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
                bricksGrid[row][col] = brick;
                bricksCounter.increment();
            }
        }
    }

    private void createLifeCounters(ImageReader imageReader) {
        Renderable heartImage = imageReader.readImage("assets/heart.png", true);
        float yPos = windowDimensions.y() - LIFE_COUNTERS_DISTANCE_FROM_BOTTOM;

        NumericLifeCounter numericCounter = new NumericLifeCounter(
                new Vector2(BORDER_WIDTH + NUMERIC_COUNTER_OFFSET, yPos),
                new Vector2(HEART_SIZE, HEART_SIZE),
                INITIAL_LIVES);
        gameObjects().addGameObject(numericCounter, Layer.UI);
        lifeObservers.add(numericCounter);

        GraphicLifeCounter graphicCounter = new GraphicLifeCounter(
                new Vector2(BORDER_WIDTH + GRAPHIC_COUNTER_OFFSET, yPos),
                new Vector2(HEART_SIZE, HEART_SIZE),
                heartImage,
                gameObjects(),
                INITIAL_LIVES,
                MAX_LIVES);
        gameObjects().addGameObject(graphicCounter, Layer.UI);
        lifeObservers.add(graphicCounter);
    }

    /**
     * Runs the game.
     *
     * @param args Optional: the number of bricks per row and the number of rows.
     */
    public static void main(String[] args) {
        BrickerGameManager gameManager;
        if (args.length == 2) {
            int bricksPerRow = Integer.parseInt(args[0]);
            int brickRows = Integer.parseInt(args[1]);
            gameManager = new BrickerGameManager(
                    "Bricker", WINDOW_DIMENSIONS, bricksPerRow, brickRows);
        } else {
            gameManager = new BrickerGameManager("Bricker", WINDOW_DIMENSIONS);
        }
        gameManager.run();
    }
}
