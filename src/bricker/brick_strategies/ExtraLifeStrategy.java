package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Heart;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

/**
 * A brick behavior that drops a heart from the brick's center when the brick breaks.
 * If the main paddle catches the heart, the player gets one life.
 * It runs the wrapped behavior (which removes the brick) first.
 */
public class ExtraLifeStrategy implements CollisionStrategy {
    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable heartImage;
    private final Vector2 heartDimensions;
    private final GameObject mainPaddle;
    private final Consumer<Integer> updateLivesCallback;
    private final float windowHeight;

    /**
     * Creates the extra life behavior.
     *
     * @param wrappedStrategy     The behavior to run first (removes and counts the brick).
     * @param gameObjects         The game's object collection, to add the heart to.
     * @param heartImage          The heart's image (same as the lives display).
     * @param heartDimensions     The heart's size (same as the lives display).
     * @param mainPaddle          The paddle that can catch the heart.
     * @param updateLivesCallback Called with +1 when the heart is caught.
     * @param windowHeight        The window height; below it the heart leaves the game.
     */
    public ExtraLifeStrategy(CollisionStrategy wrappedStrategy,
                             GameObjectCollection gameObjects,
                             Renderable heartImage,
                             Vector2 heartDimensions,
                             GameObject mainPaddle,
                             Consumer<Integer> updateLivesCallback,
                             float windowHeight) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.heartImage = heartImage;
        this.heartDimensions = heartDimensions;
        this.mainPaddle = mainPaddle;
        this.updateLivesCallback = updateLivesCallback;
        this.windowHeight = windowHeight;
    }

    /**
     * Runs the wrapped behavior, then drops a heart from the brick's center.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that hit it.
     */
    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);
        Heart heart = new Heart(Vector2.ZERO, heartDimensions, heartImage, gameObjects,
                mainPaddle, updateLivesCallback, windowHeight);
        heart.setCenter(thisObj.getCenter());
        gameObjects.addGameObject(heart);
    }
}
