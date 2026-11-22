package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

public class ExtraPaddle extends Paddle{
    private static final int MAX_COLLISION = 4;
    private final GameObjectCollection gameObjects;
    private int collisionCount=0;
    private final Counter activeExtraPaddles;
    /**
     * Construct a new GameObject instance.
     *
     * @param topLeftCorner Position of the object, in window coordinates (pixels).
     *                      Note that (0,0) is the top-left corner of the window.
     * @param dimensions    Width and height in window coordinates.
     * @param renderable    The renderable representing the object. Can be null, in which case
     * @param inputListener
     * @param minX          The paddle's left edge never goes left of this x.
     * @param maxX          The paddle's right edge never goes right of this x.
     */
    public ExtraPaddle(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable, UserInputListener inputListener, float minX, float maxX, GameObjectCollection gameObjects, Counter activeExtraPaddles) {
        super(topLeftCorner, dimensions, renderable, inputListener, minX, maxX);
        this.gameObjects = gameObjects;
        this.activeExtraPaddles = activeExtraPaddles;
    }

    public void onCollisionEnter(GameObject other, Collision collision){
        super.onCollisionEnter(other, collision);
        collisionCount++;
        if(collisionCount>=MAX_COLLISION){
            gameObjects.removeGameObject(this, Constants.EXTRA_PADDLE_LAYER);
            activeExtraPaddles.decrement();
        }
    }
}
