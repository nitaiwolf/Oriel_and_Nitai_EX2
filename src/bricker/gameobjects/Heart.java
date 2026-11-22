package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

/**
 * A heart that falls straight down. If the main paddle catches it, the player gets one life;
 * if it falls below the window, it disappears. It collides only with the main paddle.
 */
public class Heart extends GameObject {
    private static final float FALL_SPEED = 100;
    private static final int LIVES_GAINED = 1;

    private final GameObjectCollection gameObjects;
    private final GameObject mainPaddle;
    private final Consumer<Integer> updateLivesCallback;
    private final float windowHeight;

    /**
     * Creates a heart that starts falling right away.
     *
     * @param topLeftCorner       Position of the heart, in window coordinates (pixels).
     * @param dimensions          The heart's size.
     * @param renderable          The heart's image.
     * @param gameObjects         The game's object collection, to remove the heart from.
     * @param mainPaddle          The only object the heart collides with.
     * @param updateLivesCallback Called with +1 when the main paddle catches the heart.
     * @param windowHeight        The window height; below it the heart leaves the game.
     */
    public Heart(Vector2 topLeftCorner,
                 Vector2 dimensions,
                 Renderable renderable,
                 GameObjectCollection gameObjects,
                 GameObject mainPaddle,
                 Consumer<Integer> updateLivesCallback,
                 float windowHeight) {
        super(topLeftCorner, dimensions, renderable);
        this.gameObjects = gameObjects;
        this.mainPaddle = mainPaddle;
        this.updateLivesCallback = updateLivesCallback;
        this.windowHeight = windowHeight;
        setVelocity(Vector2.DOWN.mult(FALL_SPEED));
    }

    /**
     * The heart collides only with the main paddle object itself, so the extra paddle
     * (which is also a Paddle) cannot catch it.
     *
     * @param other The other object.
     * @return true only for the main paddle.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other == mainPaddle;
    }

    /**
     * Gives the player one life and removes the heart. The life is given only once.
     *
     * @param other     The main paddle.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (gameObjects.removeGameObject(this)) {
            updateLivesCallback.accept(LIVES_GAINED);
        }
    }

    /**
     * Moves the heart, and removes it once it has fallen below the window.
     *
     * @param deltaTime The time since the last frame, in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getTopLeftCorner().y() > windowHeight) {
            gameObjects.removeGameObject(this);
        }
    }
}
