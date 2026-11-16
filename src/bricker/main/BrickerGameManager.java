package bricker.main;

import bricker.gameobjects.Ball;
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
    private Ball ball;
    private Vector2 windowDimensions;
    private WindowController windowController;

    public BrickerGameManager(String windowTitle, Vector2 windowDimensions) {
        super(windowTitle, windowDimensions);
    }

    @Override
    public void initializeGame(ImageReader imageReader,
                               SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowController = windowController;
        windowDimensions = windowController.getWindowDimensions();

        createBall(imageReader, soundReader);
        createPaddle(imageReader, inputListener);
        createBorders();
        createBackground(imageReader);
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
                BORDER_RENDERABLE));
        // right border
        gameObjects().addGameObject(new GameObject(
                new Vector2(windowDimensions.x() - BORDER_WIDTH, 0),
                new Vector2(BORDER_WIDTH, windowDimensions.y()),
                BORDER_RENDERABLE));
        // top border
        gameObjects().addGameObject(new GameObject(
                Vector2.ZERO,
                new Vector2(windowDimensions.x(), BORDER_WIDTH),
                BORDER_RENDERABLE));
    }

    private void createBackground(ImageReader imageReader) {
        Renderable backgroundImage = imageReader.readImage(
                "assets/DARK_BG2_small.jpeg", false);
        GameObject background = new GameObject(
                Vector2.ZERO, windowDimensions, backgroundImage);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }

    public static void main(String[] args) {
        new BrickerGameManager("Bricker", new Vector2(700, 500)).run();
    }
}
