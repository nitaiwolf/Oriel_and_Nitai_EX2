package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;
import java.util.function.Consumer;

/**
 * Chooses the behavior of each brick: basic with probability 1/2, and each of the four
 * special behaviors with probability 1/8. Every special behavior wraps the basic one.
 */
public class BrickStrategyFactory {
    // A roll from 0 to 7: 0-3 is basic (1/2), and each special behavior has one value (1/8).
    private static final int NUM_OUTCOMES = 8;
    private static final int PUCKS = 4;
    private static final int EXTRA_PADDLE = 5;
    private static final int EXPLODING_BRICK = 6;
    private static final int EXTRA_LIFE = 7;

    private final Random random = new Random();
    private final CollisionStrategy basicStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable puckImage;
    private final Sound ballCollisionSound;
    private final Vector2 puckDimensions;
    private final float ballSpeed;
    private final float windowHeight;
    private final Renderable paddleImage;
    private final UserInputListener inputListener;
    private final Counter activeExtraPaddles;
    private final Vector2 extraPaddleCenter;
    private final Vector2 paddleDimensions;
    private final Vector2 xBounds;
    private final Brick[][] bricksGrid;
    private final Sound explosionSound;
    private final Renderable heartImage;
    private final Vector2 heartDimensions;
    private final GameObject mainPaddle;
    private final Consumer<Integer> updateLivesCallback;

    /**
     * Creates a factory that hands out brick behaviors.
     *
     * @param basicStrategy       The basic behavior; shared by basic bricks and wrapped by
     *                            every special behavior.
     * @param gameObjects         The game's object collection.
     * @param puckImage           The puck image.
     * @param ballCollisionSound  The sound a puck makes when it hits something.
     * @param puckDimensions      The size of a puck.
     * @param ballSpeed           The speed of a new puck.
     * @param windowHeight        The window height; pucks and hearts below it leave the game.
     * @param paddleImage         The extra paddle's image.
     * @param inputListener       Keyboard input, so the extra paddle can move.
     * @param activeExtraPaddles  The number of extra paddles in the game.
     * @param extraPaddleCenter   Where a new extra paddle appears.
     * @param paddleDimensions    The extra paddle's size.
     * @param xBounds             The x limits of the extra paddle: (minX, maxX).
     * @param bricksGrid          All bricks by [row][col], for the exploding brick.
     * @param explosionSound      The explosion sound.
     * @param heartImage          The falling heart's image.
     * @param heartDimensions     The falling heart's size.
     * @param mainPaddle          The only paddle that can catch a falling heart.
     * @param updateLivesCallback Called with +1 when a heart is caught.
     */
    public BrickStrategyFactory(CollisionStrategy basicStrategy,
                                GameObjectCollection gameObjects,
                                Renderable puckImage,
                                Sound ballCollisionSound,
                                Vector2 puckDimensions,
                                float ballSpeed,
                                float windowHeight,
                                Renderable paddleImage,
                                UserInputListener inputListener,
                                Counter activeExtraPaddles,
                                Vector2 extraPaddleCenter,
                                Vector2 paddleDimensions,
                                Vector2 xBounds,
                                Brick[][] bricksGrid,
                                Sound explosionSound,
                                Renderable heartImage,
                                Vector2 heartDimensions,
                                GameObject mainPaddle,
                                Consumer<Integer> updateLivesCallback) {
        this.basicStrategy = basicStrategy;
        this.gameObjects = gameObjects;
        this.puckImage = puckImage;
        this.ballCollisionSound = ballCollisionSound;
        this.puckDimensions = puckDimensions;
        this.ballSpeed = ballSpeed;
        this.windowHeight = windowHeight;
        this.paddleImage = paddleImage;
        this.inputListener = inputListener;
        this.activeExtraPaddles = activeExtraPaddles;
        this.extraPaddleCenter = extraPaddleCenter;
        this.paddleDimensions = paddleDimensions;
        this.xBounds = xBounds;
        this.bricksGrid = bricksGrid;
        this.explosionSound = explosionSound;
        this.heartImage = heartImage;
        this.heartDimensions = heartDimensions;
        this.mainPaddle = mainPaddle;
        this.updateLivesCallback = updateLivesCallback;
    }

    /**
     * Randomly chooses the behavior of one brick.
     *
     * @return the basic behavior with probability 1/2, otherwise one of the four special
     * behaviors (1/8 each).
     */
    public CollisionStrategy getStrategy() {
        switch (random.nextInt(NUM_OUTCOMES)) {
            case PUCKS:
                return new PuckStrategy(basicStrategy, gameObjects, puckImage, ballCollisionSound,
                        puckDimensions, ballSpeed, windowHeight, random);
            case EXTRA_PADDLE:
                return new ExtraPaddleStrategy(basicStrategy, gameObjects, paddleImage,
                        inputListener, activeExtraPaddles, extraPaddleCenter, paddleDimensions,
                        xBounds);
            case EXPLODING_BRICK:
                return new ExplodingBrickStrategy(basicStrategy, bricksGrid, explosionSound);
            case EXTRA_LIFE:
                return new ExtraLifeStrategy(basicStrategy, gameObjects, heartImage,
                        heartDimensions, mainPaddle, updateLivesCallback, windowHeight);
            default:
                return basicStrategy;
        }
    }
}
