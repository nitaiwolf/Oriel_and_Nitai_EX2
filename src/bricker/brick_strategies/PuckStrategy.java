package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Puck;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.Random;

/**
 * A brick behavior that releases 2 pucks from the brick's center when the brick breaks.
 * It runs the wrapped behavior (which removes the brick) first.
 */
public class PuckStrategy implements CollisionStrategy {
    private static final int NUM_PUCKS = 2;

    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable puckImage;
    private final Sound collisionSound;
    private final Vector2 puckDimensions;
    private final float ballSpeed;
    private final float windowHeight;
    private final Random random;

    /**
     * Creates the pucks behavior.
     *
     * @param wrappedStrategy The behavior to run first (removes and counts the brick).
     * @param gameObjects     The game's object collection, to add the pucks to.
     * @param puckImage       The puck image.
     * @param collisionSound  The sound a puck makes when it hits something.
     * @param puckDimensions  The size of a puck.
     * @param ballSpeed       The speed of a new puck.
     * @param windowHeight    The window height; a puck below it leaves the game.
     * @param random          Used to choose each puck's direction.
     */
    public PuckStrategy(CollisionStrategy wrappedStrategy, GameObjectCollection gameObjects,
                        Renderable puckImage, Sound collisionSound, Vector2 puckDimensions,
                        float ballSpeed, float windowHeight, Random random) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.puckImage = puckImage;
        this.collisionSound = collisionSound;
        this.puckDimensions = puckDimensions;
        this.ballSpeed = ballSpeed;
        this.windowHeight = windowHeight;
        this.random = random;
    }

    /**
     * Runs the wrapped behavior, then adds 2 pucks at the brick's center, each moving in a
     * random direction on the upper half of the unit circle (as in the instructions, 2.2.1.4).
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that hit it.
     */
    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);
        for (int i = 0; i < NUM_PUCKS; i++) {
            Puck puck = new Puck(Vector2.ZERO, puckDimensions, puckImage, collisionSound,
                    gameObjects, windowHeight);
            puck.setCenter(thisObj.getCenter());
            double angle = random.nextDouble() * Math.PI;
            puck.setVelocity(new Vector2((float) Math.cos(angle), (float) Math.sin(angle))
                    .mult(ballSpeed));
            gameObjects.addGameObject(puck);
        }
    }
}
