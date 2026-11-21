package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * A second paddle that moves like the main one and disappears after it is hit 4 times.
 */
public class ExtraPaddle extends Paddle {
    private static final int MAX_COLLISIONS = 4;
    private final GameObjectCollection gameObjects;
    private final Counter activeExtraPaddles;
    private int collisionCount = 0;

    /**
     * Creates an extra paddle.
     *
     * @param topLeftCorner      Position of the paddle, in window coordinates (pixels).
     * @param dimensions         The paddle's width and height.
     * @param renderable         The paddle's image.
     * @param inputListener      Keyboard input, used to read the arrow keys.
     * @param minX               The paddle's left edge never goes left of this x.
     * @param maxX               The paddle's right edge never goes right of this x.
     * @param gameObjects        The game's object collection, to remove the paddle from.
     * @param activeExtraPaddles The number of extra paddles in the game; decreased when
     *                           this paddle disappears.
     */
    public ExtraPaddle(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                       UserInputListener inputListener, float minX, float maxX,
                       GameObjectCollection gameObjects, Counter activeExtraPaddles) {
        super(topLeftCorner, dimensions, renderable, inputListener, minX, maxX);
        this.gameObjects = gameObjects;
        this.activeExtraPaddles = activeExtraPaddles;
    }

    /**
     * Counts the hit, and removes the paddle on the 4th hit.
     *
     * @param other     The object that hit the paddle.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        collisionCount++;
        // removeGameObject is true only once, so extra hits in the same frame don't decrement.
        if (collisionCount >= MAX_COLLISIONS && gameObjects.removeGameObject(this)) {
            activeExtraPaddles.decrement();
        }
    }
}
