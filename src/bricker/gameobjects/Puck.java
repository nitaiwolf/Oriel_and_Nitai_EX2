package bricker.gameobjects;

import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * An extra ball that leaves the game when it falls below the window.
 * Losing a puck does not cost a life.
 */
public class Puck extends Ball {
    private final GameObjectCollection gameObjects;
    private final float windowHeight;

    /**
     * Creates a puck.
     *
     * @param topLeftCorner  Position of the puck, in window coordinates (pixels).
     * @param dimensions     The puck's width and height.
     * @param renderable     The puck's image.
     * @param collisionSound The sound played when the puck hits something.
     * @param gameObjects    The game's object collection, to remove the puck from.
     * @param windowHeight   The window height; below it the puck leaves the game.
     */
    public Puck(Vector2 topLeftCorner,
                Vector2 dimensions,
                Renderable renderable,
                Sound collisionSound,
                GameObjectCollection gameObjects,
                float windowHeight) {
        super(topLeftCorner, dimensions, renderable, collisionSound);
        this.gameObjects = gameObjects;
        this.windowHeight = windowHeight;
    }

    /**
     * Moves the puck, and removes it once it has fallen below the window.
     *
     * @param deltaTime The time since the last frame, in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getCenter().y() > windowHeight) {
            gameObjects.removeGameObject(this, Constants.BALLS_LAYER);
        }
    }
}
