package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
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
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static bricker.gameobjects.Constants.*;

public class BrickerGameManager extends GameManager {
    private static final int BORDER_WIDTH = 10;
    private static final int PADDLE_HEIGHT = 20;
    private static final int PADDLE_WIDTH = 100;
    private static final int PADDLE_DISTANCE_FROM_BOTTOM = 30;
    private static final int BALL_RADIUS = 20;
    private static final float BALL_SPEED = 300;
    private static final Renderable BORDER_RENDERABLE =
            new RectangleRenderable(new Color(24, 90, 50));
    private static final int BRICK_WIDTH = 80;
    private static final int BRICK_HEIGHT = 20;
    private static final int BRICK_GAP = 3;
    private static final int DEFAULT_BRICK_ROWS = 7;
    private static final int DEFAULT_BRICKS_PER_ROW = 8;
    private static final int INITIAL_LIVES = 3;
    private static final int MAX_LIVES = 3;//DEFAULT VALUE BY NITAI
    private static final int HEART_SIZE = 20;
    private final int brickRows;
    private final int bricksPerRow;
    private final List<LifeObserver> lifeObservers = new ArrayList<>();
    private Ball ball;
    private Vector2 windowDimensions;
    private WindowController windowController;
    private BasicCollisionStrategy collisionStrategy;
    private Counter bricksCounter;
    private UserInputListener inputListener;
    private int lives;
    private boolean winPending;

    public BrickerGameManager(String windowTitle, Vector2 windowDimensions,
                              int bricksPerRow, int brickRows) {
        super(windowTitle, windowDimensions);
        this.bricksPerRow = bricksPerRow;
        this.brickRows = brickRows;
    }

    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        this(windowTitle, windowDimensions, DEFAULT_BRICKS_PER_ROW, DEFAULT_BRICK_ROWS);
    }

    @Override
    public void initializeGame(ImageReader imageReader,
                               SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowController = windowController;
        this.inputListener = inputListener;
        windowDimensions = windowController.getWindowDimensions();

        this.lives=INITIAL_LIVES;
        this.winPending = false;
        this.lifeObservers.clear();
        this.bricksCounter = new Counter(0);

        Sound brickRemovedSound = soundReader.readSound("assets/Bubble5_4.wav");
        this.collisionStrategy = new BasicCollisionStrategy(
                gameObjects(), bricksCounter, brickRemovedSound);

        createBall(imageReader, soundReader);
        createPaddle(imageReader, inputListener);
        createBorders();
        createBackground(imageReader);
        createBricks(imageReader);
        createLifeCounters(imageReader);

        //Balls collision
        gameObjects().layers().shouldLayersCollide(BALLS_LAYER, Layer.STATIC_OBJECTS, true);
        gameObjects().layers().shouldLayersCollide(BALLS_LAYER, MAIN_PADDLE_LAYER, true);
        gameObjects().layers().shouldLayersCollide(BALLS_LAYER, EXTRA_PADDLE_LAYER, true);
        gameObjects().layers().shouldLayersCollide(BALLS_LAYER, BALLS_LAYER, true);
        gameObjects().layers().shouldLayersCollide(BALLS_LAYER, HEARTS_LAYER, false);

        //hearts collision
        gameObjects().layers().shouldLayersCollide(
                Constants.HEARTS_LAYER, Constants.MAIN_PADDLE_LAYER, true);
        gameObjects().layers().shouldLayersCollide(
                Constants.HEARTS_LAYER, Layer.STATIC_OBJECTS, false);
        gameObjects().layers().shouldLayersCollide(
                Constants.HEARTS_LAYER, Constants.BALLS_LAYER, false);
        gameObjects().layers().shouldLayersCollide(
                Constants.HEARTS_LAYER, Constants.EXTRA_PADDLE_LAYER, false);
        gameObjects().layers().shouldLayersCollide(
                Constants.HEARTS_LAYER, Constants.HEARTS_LAYER, false);

        // ExtraPaddle collision
        gameObjects().layers().shouldLayersCollide(EXTRA_PADDLE_LAYER, BALLS_LAYER, true);
        gameObjects().layers().shouldLayersCollide(EXTRA_PADDLE_LAYER, Layer.STATIC_OBJECTS, true);
        gameObjects().layers().shouldLayersCollide(EXTRA_PADDLE_LAYER, HEARTS_LAYER, false);


    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameEnd();
    }

    private void checkForGameEnd() {
        String prompt = "";
        if (bricksCounter.value() <= 0 || inputListener.isKeyPressed(KeyEvent.VK_W)) {
            // The last brick is already out of the object list, but the screen is only
            // redrawn after update() returns. Wait one frame so the player sees it vanish
            // before the dialog (which blocks) opens.
            if (!winPending) {
                winPending = true;
                return;
            }
            prompt = "You win! Play again?";
        }
        // The top, left and right walls bounce the ball, so it can only leave from the bottom.
        else if (ball.getCenter().y() > windowDimensions.y()) {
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
        gameObjects().addGameObject(ball, BALLS_LAYER);
        resetBall();
    }
    private void resetBall(){
        ball.setCenter(windowDimensions.mult(0.5f));
        float ballVelX = BALL_SPEED;
        float ballVelY = BALL_SPEED;
        Random rand = new Random();
        if (rand.nextBoolean())
            ballVelX *= -1;
        if (rand.nextBoolean())
            ballVelY *= -1;
        ball.setVelocity(new Vector2(ballVelX, ballVelY));
    }

    private void createPaddle(ImageReader imageReader, UserInputListener inputListener) {
        Renderable paddleImage = imageReader.readImage("assets/paddle.png", true);
        GameObject paddle = new Paddle(
                Vector2.ZERO,
                new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
                paddleImage,
                inputListener,
                BORDER_WIDTH,
                windowDimensions.x() - BORDER_WIDTH);
        paddle.setCenter(new Vector2(
                windowDimensions.x() / 2,
                windowDimensions.y() - PADDLE_DISTANCE_FROM_BOTTOM));
        gameObjects().addGameObject(paddle, MAIN_PADDLE_LAYER);
    }

    private void createBorders() {
        // left border
        gameObjects().addGameObject(new GameObject(
                Vector2.ZERO,
                new Vector2(BORDER_WIDTH, windowDimensions.y()),
                BORDER_RENDERABLE),Layer.STATIC_OBJECTS);
        // right border
        gameObjects().addGameObject(new GameObject(
                new Vector2(windowDimensions.x() - BORDER_WIDTH, 0),
                new Vector2(BORDER_WIDTH, windowDimensions.y()),
                BORDER_RENDERABLE), Layer.STATIC_OBJECTS);
        // top border
        gameObjects().addGameObject(new GameObject(
                Vector2.ZERO,
                new Vector2(windowDimensions.x(), BORDER_WIDTH),
                BORDER_RENDERABLE),Layer.STATIC_OBJECTS);
    }

    private void createBackground(ImageReader imageReader) {
        Renderable backgroundImage = imageReader.readImage(
                "assets/DARK_BG2_small.jpeg", false);
        GameObject background = new GameObject(
                Vector2.ZERO, windowDimensions, backgroundImage);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }

    private void createBricks(ImageReader imageReader) {
        Renderable brickImage = imageReader.readImage("assets/brick.png", false);

        // The row spans the whole space between the left and right walls:
        // the first brick touches the left wall, the last touches the right wall,
        // and the leftover space is split equally between the gaps.
        float innerWidth = windowDimensions.x() - 2 * BORDER_WIDTH;
        // Shrink the bricks only if BRICK_WIDTH-wide bricks can't fit with a minimal gap.
        float brickWidth = Math.min(BRICK_WIDTH,
                (innerWidth - (bricksPerRow - 1) * BRICK_GAP) / bricksPerRow);
        float horizontalGap = 0;
        float firstBrickX = BORDER_WIDTH + (innerWidth - brickWidth) / 2; // a single brick is centered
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
                        collisionStrategy,
                        row,
                        col
                );
                gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
                bricksCounter.increment();
            }
        }
    }


    private void createLifeCounters(ImageReader imageReader) {
        Renderable heartImage = imageReader.readImage("assets/heart.png", true);
        float yPos = windowDimensions.y() - 30;

        // תצוגה נומרית
        NumericLifeCounter numericCounter = new NumericLifeCounter(
                new Vector2(BORDER_WIDTH + 5, yPos),
                new Vector2(HEART_SIZE, HEART_SIZE),
                INITIAL_LIVES);
        gameObjects().addGameObject(numericCounter, Layer.UI);
        lifeObservers.add(numericCounter);

        // תצוגה גרפית
        GraphicLifeCounter graphicCounter = new GraphicLifeCounter(
                new Vector2(BORDER_WIDTH + 30, yPos),
                new Vector2(HEART_SIZE, HEART_SIZE),
                heartImage,
                gameObjects(),
                INITIAL_LIVES,
                MAX_LIVES);
        gameObjects().addGameObject(graphicCounter, Layer.UI);
        lifeObservers.add(graphicCounter);
    }
    public void updateLives(int delta) {
        int newLives = Math.min(lives + delta, MAX_LIVES);
        if (newLives == lives) {
            return;
        }
        lives = newLives;
        if (lives > 0) {
            for (LifeObserver observer : lifeObservers) {
                observer.onLifeChanged(lives);
            }
        }
    }

    public static void main(String[] args) {
        BrickerGameManager gameManager;
        if (args.length == 2) {
            int bricksPerRow = Integer.parseInt(args[0]);
            int brickRows = Integer.parseInt(args[1]);
            gameManager = new BrickerGameManager(
                    "Bricker", new Vector2(700, 500), bricksPerRow, brickRows);
        } else {
            gameManager = new BrickerGameManager(
                    "Bricker", new Vector2(700, 500));
        }
        gameManager.run();
    }
}
