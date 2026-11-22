package bricker.gameobjects;


import bricker.gameobjects.Constants;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

public class Heart extends GameObject {
    private static final float FALL_SPEED = 100f;
    private final GameObjectCollection gameObjects;
    private final Consumer<Integer> updateLivesCallback;
    private final float windowHeight;

    public Heart(Vector2 topLeftCorner,
                             Vector2 dimensions,
                             Renderable renderable,
                             GameObjectCollection gameObjects,
                             Consumer<Integer> updateLivesCallback,
                             float windowHeight) {
        super(topLeftCorner, dimensions, renderable);
        this.gameObjects = gameObjects;
        this.updateLivesCallback = updateLivesCallback;
        this.windowHeight = windowHeight;
        setVelocity(new Vector2(0, FALL_SPEED));
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision){
        super.onCollisionEnter(other, collision);
        updateLivesCallback.accept(1);
        gameObjects.removeGameObject(this, Constants.HEARTS_LAYER);
    }
    @Override
    public void update(float deltaTime){
        super.update(deltaTime);
        if(getCenter().y() > windowHeight){
            gameObjects.removeGameObject(this, Constants.HEARTS_LAYER);
        }
    }
}
