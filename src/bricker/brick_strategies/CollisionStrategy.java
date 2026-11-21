package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;

/**
 * What happens when a brick is hit.
 */
public interface CollisionStrategy {
    /**
     * Called when something hits the brick.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that hit it.
     */
    void onCollision(Brick thisObj, GameObject otherObj);
}
