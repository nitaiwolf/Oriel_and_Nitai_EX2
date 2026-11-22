package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A brick in the brick grid. When it is hit, it passes the hit to its collision strategy,
 * which decides what happens (removing the brick, releasing pucks, exploding, ...).
 */
public class Brick extends GameObject {
    private final CollisionStrategy collisionStrategy;
    private final int row;
    private final int col;
    private boolean isBroken = false;

    /**
     * Creates a brick.
     *
     * @param topLeftCorner     Position of the brick, in window coordinates (pixels).
     * @param dimensions        The brick's width and height.
     * @param renderable        The brick's image.
     * @param collisionStrategy What happens when the brick is hit.
     * @param row               The brick's row in the grid (0 is the top row).
     * @param col               The brick's column in the grid (0 is the leftmost column).
     */
    public Brick(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                 CollisionStrategy collisionStrategy, int row, int col) {
        super(topLeftCorner, dimensions, renderable);
        this.collisionStrategy = collisionStrategy;
        this.row = row;
        this.col = col;
    }

    /** @return this brick's row in the brick grid (0 is the top row). */
    public int getRow() {
        return row;
    }

    /** @return this brick's column in the brick grid (0 is the leftmost column). */
    public int getCol() {
        return col;
    }

    /** @return true if this brick was already broken. */
    public boolean isBroken() {
        return isBroken;
    }

    /**
     * Breaks the brick: runs its collision strategy, but only the first time.
     * Used when something hits the brick and when an exploding neighbor breaks it.
     *
     * @param cause The object that broke the brick.
     */
    public void triggerCollision(GameObject cause) {
        if (isBroken) {
            return;
        }
        isBroken = true;
        collisionStrategy.onCollision(this, cause);
    }

    /**
     * Breaks the brick when something hits it.
     *
     * @param other     The object that hit the brick.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        triggerCollision(other);
    }
}
