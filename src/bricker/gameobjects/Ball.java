package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A ball that bounces off everything it hits and plays a sound on every hit.
 */
public class Ball extends GameObject {
    private final Sound collisionSound;

    /**
     * Creates a ball.
     *
     * @param topLeftCorner  Position of the ball, in window coordinates (pixels).
     * @param dimensions     The ball's width and height.
     * @param renderable     The ball's image.
     * @param collisionSound The sound played when the ball hits something.
     */
    public Ball(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                Sound collisionSound) {
        super(topLeftCorner, dimensions, renderable);
        this.collisionSound = collisionSound;
    }

    /**
     * Bounces the ball off the other object and plays the collision sound.
     *
     * @param other     The object the ball hit.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        setVelocity(getVelocity().flipped(collision.getNormal()));
        collisionSound.play();
    }
}
