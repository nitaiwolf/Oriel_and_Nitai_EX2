package bricker.gameobjects;


import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;


public class Brick  extends GameObject{
    private final CollisionStrategy collisionStrategy;
    private final int row;
    private final int col;
    private boolean isBroken = false;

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

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        triggerCollision(other);
    }

    public void triggerCollision(GameObject other) {
        if (isBroken) {
            return; // אם הלבנה כבר נשברה (ע"י כדור או פיצוץ קודם) — לא עושים כלום!
        }
        isBroken = true;
        collisionStrategy.onCollision(this, other);
    }
}
