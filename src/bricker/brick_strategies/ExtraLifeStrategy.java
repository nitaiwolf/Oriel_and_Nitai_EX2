package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Constants;
import bricker.gameobjects.Heart;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

public class ExtraLifeStrategy implements CollisionStrategy {
    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable heartImage;
    private final Vector2 heartDimensions;
    private final Consumer<Integer> updateLivesCallback;
    private final float windowHeight;

    public ExtraLifeStrategy(CollisionStrategy wrappedStrategy,
                             GameObjectCollection gameObjects,
                             Renderable heartImage,
                             Vector2 heartDimensions,
                             Consumer<Integer> updateLivesCallback,
                             float windowHeight) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.heartImage = heartImage;
        this.heartDimensions = heartDimensions;
        this.updateLivesCallback = updateLivesCallback;
        this.windowHeight = windowHeight;
    }

    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);

        Heart heart = new Heart(
                Vector2.ZERO,
                heartDimensions,
                heartImage,
                gameObjects,
                updateLivesCallback,
                windowHeight);
        heart.setCenter(thisObj.getCenter());
        gameObjects.addGameObject(heart, Constants.HEARTS_LAYER);
    }
}