package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.Sound;
import danogl.util.Counter;

/**
 * The basic brick behavior: the brick is removed, counted, and a sound is played.
 */
public class BasicCollisionStrategy implements CollisionStrategy {
    private final GameObjectCollection gameObjects;
    private final Counter bricksCounter;
    private final Sound brickRemovedSound;

    /**
     * Creates the basic behavior.
     *
     * @param gameObjects       The game's object collection, to remove bricks from.
     * @param bricksCounter     The number of bricks left; decreased for every removed brick.
     * @param brickRemovedSound The sound played when a brick is removed.
     */
    public BasicCollisionStrategy(GameObjectCollection gameObjects,
                                  Counter bricksCounter,
                                  Sound brickRemovedSound) {
        this.gameObjects = gameObjects;
        this.bricksCounter = bricksCounter;
        this.brickRemovedSound = brickRemovedSound;
    }

    /**
     * Removes the brick. The counter and sound change only if the brick was really removed,
     * so a brick hit twice in the same frame is counted once.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that hit it.
     */
    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        if (gameObjects.removeGameObject(thisObj, Layer.STATIC_OBJECTS)) {
            bricksCounter.decrement();
            brickRemovedSound.play();
        }
    }
}
