//package bricker.bouncing_ball;
//
//import bricker.gameobjects.AIPaddle;
//import bricker.gameobjects.Ball;
//import bricker.gameobjects.Paddle;
//import danogl.GameManager;
//import danogl.GameObject;
//import danogl.collisions.Layer;
//import danogl.components.CoordinateSpace;
//import danogl.gui.*;
//import danogl.gui.rendering.RectangleRenderable;
//import danogl.gui.rendering.Renderable;
//import danogl.util.Vector2;
//
//import java.awt.*;
//import java.util.Random;
//
//public class    BouncingBallGameManager extends GameManager {
//    private static final int BORDER_WIDTH = 10;
//    private static final int PADDLE_HEIGHT = 20;
//    private static final int PADDLE_WIDTH = 100;
//    private static final int BALL_RADIUS = 20;
//    private static final float BALL_SPEED = 300;
//    private static final Renderable BORDER_RENDERABLE =
//            new RectangleRenderable(new Color(24, 90, 50));
//    private Ball ball;
//    private Vector2 windowDimensions;
//    private WindowController windowController;
//
//    public BouncingBallGameManager(String windowTitle, Vector2 windowDimensions) {
//        super(windowTitle, windowDimensions);
//    }
//
//    @Override
//    public void initializeGame(ImageReader imageReader,
//                               SoundReader soundReader,
//                               UserInputListener inputListener,
//                               WindowController windowController) {
//        this.windowController = windowController;
//        //initialization
//        super.initializeGame(imageReader, soundReader, inputListener, windowController);
//        windowDimensions = windowController.getWindowDimensions();
//
//        //create ball
//        createBall(imageReader, soundReader, windowController);
//
//        //create paddles
//        Renderable paddleImage = imageReader.readImage(
//                "assets/paddle.png", true);
//        createUserPaddle(paddleImage, inputListener, windowDimensions);
//        createAIPaddle(windowDimensions, paddleImage);
//
//        //create borders
//        createBorders(windowDimensions);
//
//        // create background
//        createBackground(imageReader, windowDimensions);
//    }
//
//    @Override
//    public void update(float deltaTime) {
//        super.update(deltaTime);
//        checkForGameEnd();
//    }
//
//    private void checkForGameEnd() {
//        double ballHeight = ball.getCenter().y();
//
//        String prompt = "";
//        if(ballHeight < 0) {
//            //we lost
//            prompt = "You win!";
//        }
//        if(ballHeight > windowDimensions.y()) {
//            //we win
//            prompt = "You Lose!";
//        }
//        if(!prompt.isEmpty()) {
//            prompt += " Play again?";
//            if(windowController.openYesNoDialog(prompt))
//                windowController.resetGame();
//            else
//                windowController.closeWindow();
//        }
//    }
//
//    private void createBall(ImageReader imageReader, SoundReader soundReader, WindowController windowController) {
//        Renderable ballImage =
//                imageReader.readImage("assets/ball.png", true);
//        Sound collisionSound = soundReader.readSound("assets/blop.wav");
//        ball = new Ball(
//                Vector2.ZERO, new Vector2(BALL_RADIUS, BALL_RADIUS), ballImage, collisionSound);
//
//        Vector2 windowDimensions = windowController.getWindowDimensions();
//        ball.setCenter(windowDimensions.mult(0.5f));
//        gameObjects().addGameObject(ball);
//
//        float ballVelX = BALL_SPEED;
//        float ballVelY = BALL_SPEED;
//        Random rand = new Random();
//        if(rand.nextBoolean())
//            ballVelX *= -1;
//        if(rand.nextBoolean())
//            ballVelY *= -1;
//        ball.setVelocity(new Vector2(ballVelX, ballVelY));
//    }
//
//    private void createUserPaddle(Renderable paddleImage, UserInputListener inputListener, Vector2 windowDimensions) {
//        GameObject userPaddle = new Paddle(
//                Vector2.ZERO,
//                new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT),
//                paddleImage,
//                inputListener,
//                BORDER_WIDTH,
//                windowDimensions.x() - BORDER_WIDTH);
//
//        userPaddle.setCenter(
//                new Vector2(windowDimensions.x()/2, (int)windowDimensions.y()-30));
//        gameObjects().addGameObject(userPaddle);
//    }
//
//    private void createAIPaddle(Vector2 windowDimensions, Renderable paddleImage) {
//        GameObject aiPaddle = new AIPaddle(
//                Vector2.ZERO, new Vector2(PADDLE_WIDTH, PADDLE_HEIGHT), paddleImage,
//                ball);
//        aiPaddle.setCenter(
//                new Vector2(windowDimensions.x()/2, 30));
//        gameObjects().addGameObject(aiPaddle);
//    }
//
//    private void createBorders(Vector2 windowDimensions) {
//        //left Border
//        gameObjects().addGameObject(
//                new GameObject(
//                        Vector2.ZERO,
//                        new Vector2(BORDER_WIDTH, windowDimensions.y()),
//                        BORDER_RENDERABLE)
//        );
//        //right Border
//        gameObjects().addGameObject(
//                new GameObject(
//                        new Vector2(windowDimensions.x()-BORDER_WIDTH, 0),
//                        new Vector2(BORDER_WIDTH, windowDimensions.y()),
//                        BORDER_RENDERABLE)
//        );
//        // top border?
//    }
//
//    private void createBackground(ImageReader imageReader, Vector2 windowDimensions) {
//        Renderable backgroundImage = imageReader.readImage(
//                "assets/DARK_BG2_small.jpeg", false);
//        GameObject background = new GameObject(
//                Vector2.ZERO, windowDimensions, backgroundImage);
//        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
//        gameObjects().addGameObject(background, Layer.BACKGROUND);
//    }
//
//    public static void main(String[] args) {
//        new BouncingBallGameManager(
//                "Bouncing Ball",
//                new Vector2(700, 500)).run();
//
//    }
//}
