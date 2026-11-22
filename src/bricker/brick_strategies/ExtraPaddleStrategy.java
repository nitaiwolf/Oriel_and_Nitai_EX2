package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.ExtraPaddle;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A brick behavior that adds an extra paddle when the brick breaks, unless one already exists.
 * It runs the wrapped behavior (which removes the brick) first.
 */
public class ExtraPaddleStrategy implements CollisionStrategy {
    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable paddleImage;
    private final UserInputListener inputListener;
    private final Counter activeExtraPaddles;
    private final Vector2 extraPaddleCenter;
    private final Vector2 paddleDimensions;
    private final Vector2 xBounds;

    /**
     * Creates the extra paddle behavior.
     *
     * @param wrappedStrategy    The behavior to run first (removes and counts the brick).
     * @param gameObjects        The game's object collection, to add the extra paddle to.
     * @param paddleImage        The image of the extra paddle (same as the main paddle).
     * @param inputListener      Keyboard input, so the extra paddle moves like the main one.
     * @param activeExtraPaddles How many extra paddles are in the game. Shared with every
     *                           ExtraPaddle, which decrements it when it disappears.
     * @param extraPaddleCenter  Where a new extra paddle appears (center of the paddle).
     * @param paddleDimensions   The size of the extra paddle (same as the main paddle).
     * @param xBounds            The x limits the extra paddle stays between: (minX, maxX).
     */
    public ExtraPaddleStrategy(CollisionStrategy wrappedStrategy,
                               GameObjectCollection gameObjects,
                               Renderable paddleImage,
                               UserInputListener inputListener,
                               Counter activeExtraPaddles,
                               Vector2 extraPaddleCenter,
                               Vector2 paddleDimensions,
                               Vector2 xBounds) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.paddleImage = paddleImage;
        this.inputListener = inputListener;
        this.activeExtraPaddles = activeExtraPaddles;
        this.extraPaddleCenter = extraPaddleCenter;
        this.paddleDimensions = paddleDimensions;
        this.xBounds = xBounds;
    }

    /**
     * Runs the wrapped behavior, then adds an extra paddle if there isn't one already.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that hit it.
     */
    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);
        if (activeExtraPaddles.value() > 0) {
            return;
        }
        ExtraPaddle extraPaddle = new ExtraPaddle(Vector2.ZERO, paddleDimensions, paddleImage,
                inputListener, xBounds.x(), xBounds.y(), gameObjects, activeExtraPaddles);
        extraPaddle.setCenter(extraPaddleCenter);
        gameObjects.addGameObject(extraPaddle);
        activeExtraPaddles.increment();
    }
}
