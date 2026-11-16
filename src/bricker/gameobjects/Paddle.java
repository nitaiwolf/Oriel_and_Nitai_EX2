package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

public class Paddle extends GameObject {
    private static final float MOVEMENT_SPEED = 400;
    private UserInputListener inputListener;
    private final float minX;
    private final float maxX;

    /**
     * Construct a new GameObject instance.
     *  @param topLeftCorner Position of the object, in window coordinates (pixels).
     *                      Note that (0,0) is the top-left corner of the window.
     * @param dimensions    Width and height in window coordinates.
     * @param renderable    The renderable representing the object. Can be null, in which case
     * @param inputListener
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

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        keepInsideLimits();

        Vector2 movementDir = Vector2.ZERO;
        if(inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            movementDir = movementDir.add(Vector2.LEFT);
        }
        if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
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
