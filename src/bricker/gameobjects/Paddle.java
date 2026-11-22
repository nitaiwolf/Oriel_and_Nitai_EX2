package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

/**
 * A paddle the player moves left and right with the arrow keys.
 * It never moves past the given x limits.
 */
public class Paddle extends GameObject {
    private static final float MOVEMENT_SPEED = 450;
    private final UserInputListener inputListener;
    private final float minX;
    private final float maxX;

    /**
     * Creates a paddle.
     *
     * @param topLeftCorner Position of the paddle, in window coordinates (pixels).
     * @param dimensions    The paddle's width and height.
     * @param renderable    The paddle's image.
     * @param inputListener Keyboard input, used to read the arrow keys.
     * @param minX          The paddle's left edge never goes left of this x.
     * @param maxX          The paddle's right edge never goes right of this x.
     */
    public Paddle(Vector2 topLeftCorner, Vector2 dimensions,
                  Renderable renderable, UserInputListener inputListener,
                  float minX, float maxX) {
        super(topLeftCorner, dimensions, renderable);
        this.inputListener = inputListener;
        this.minX = minX;
        this.maxX = maxX;
    }

    /**
     * Keeps the paddle inside its limits and sets its velocity from the arrow keys.
     *
     * @param deltaTime The time since the last frame, in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        keepInsideLimits();

        Vector2 movementDir = Vector2.ZERO;
        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            movementDir = movementDir.add(Vector2.LEFT);
        }
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            movementDir = movementDir.add(Vector2.RIGHT);
        }
        setVelocity(movementDir.mult(MOVEMENT_SPEED));
    }

    private void keepInsideLimits() {
        float leftEdge = getTopLeftCorner().x();
        float rightLimitForLeftEdge = maxX - getDimensions().x();
        if (leftEdge < minX) {
            setTopLeftCorner(new Vector2(minX, getTopLeftCorner().y()));
        } else if (leftEdge > rightLimitForLeftEdge) {
            setTopLeftCorner(new Vector2(rightLimitForLeftEdge, getTopLeftCorner().y()));
        }
    }
}
