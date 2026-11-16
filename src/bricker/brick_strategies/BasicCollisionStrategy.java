package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.Sound;
import danogl.util.Counter;


public class BasicCollisionStrategy implements CollisionStrategy {
    private final GameObjectCollection gameObjects;
    private final Counter bricksCounter;
    private final Sound brickRemovedSound;

    public BasicCollisionStrategy(GameObjectCollection gameObjects,
                                Counter bricksCounter,
                                Sound brickRemovedSound) {
        this.gameObjects = gameObjects;
        this.bricksCounter = bricksCounter;
        this.brickRemovedSound = brickRemovedSound;
    }

    public void onCollision(Brick brick, GameObject gameObject){
        System.out.println("collision with brick detected");
        if (gameObjects.removeGameObject(brick, Layer.STATIC_OBJECTS)) {
            bricksCounter.decrement();
            brickRemovedSound.play();
        }
    }
}
