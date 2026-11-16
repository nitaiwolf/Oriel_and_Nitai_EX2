package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.gameobjects.Ball;
import bricker.gameobjects.Brick;
import bricker.gameobjects.Paddle;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.*;
import java.util.Random;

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
    private static final int DEFAULT_BRICK_ROWS = 7;
    private static final int DEFAULT_BRICKS_PER_ROW = 8;
    private final int brickRows;
    private final int bricksPerRow;
    private Ball ball;
    private Vector2 windowDimensions;
    private WindowController windowController;
    private BasicCollisionStrategy collisionStrategy;
    private int bricksCounter;
    private Sound brickRemovedSound;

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
        windowDimensions = windowController.getWindowDimensions();

       this.collisionStrategy = new BasicCollisionStrategy(this);

        createBall(imageReader, soundReader);
        createPaddle(imageReader, inputListener);
        createBorders();
        createBackground(imageReader);
        createBricks(imageReader,  soundReader);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkForGameEnd();
    }

    private void checkForGameEnd() {
        // The top, left and right walls bounce the ball, so it can only leave from the bottom.
        if (ball.getCenter().y() > windowDimensions.y()) {
            if (windowController.openYesNoDialog("You Lose! Play again?"))
                windowController.resetGame();
            else
                windowController.closeWindow();
        }
    }

    private void createBall(ImageReader imageReader, SoundReader soundReader) {
        Renderable ballImage = imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        ball = new Ball(
                Vector2.ZERO, new Vector2(BALL_RADIUS, BALL_RADIUS), ballImage, collisionSound);
        ball.setCenter(windowDimensions.mult(0.2f));
        gameObjects().addGameObject(ball);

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
        gameObjects().addGameObject(paddle);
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

    private void createBricks(ImageReader imageReader, SoundReader soundReader) {
        bricksCounter = 0;
        Renderable paddleImage = imageReader.readImage("assets/brick.png", false);
        brickRemovedSound = soundReader.readSound("assets/Bubble5_4.wav");

        for (int row = 0; row < brickRows; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                float x = 10 + col * (BRICK_WIDTH + 3);
                float y = 10 + row * (BRICK_HEIGHT + 3);

                Brick brick = new Brick(
                        new Vector2(x, y),
                        new Vector2(BRICK_WIDTH, BRICK_HEIGHT),
                        paddleImage,
                        collisionStrategy,
                        row,
                        col
                );
                gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
                bricksCounter++;
            }
        }
    }

    public void removeBricks(Brick brick) {
        // removeGameObject returns false if the brick is already queued for removal,
        // e.g. when two balls hit it in the same frame, so it is counted only once.
        if (gameObjects().removeGameObject(brick, Layer.STATIC_OBJECTS)) {
            bricksCounter--;
            brickRemovedSound.play();
        }
    }

    public static void main(String[] args) {
        new BrickerGameManager("Bricker", new Vector2(700, 500),4,3).run();
    }
}
