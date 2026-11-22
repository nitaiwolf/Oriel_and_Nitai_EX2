package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.gui.Sound;

/**
 * A brick behavior that explodes when the brick breaks: it plays an explosion sound and
 * breaks the 4 neighboring bricks (above, below, left and right).
 * Each neighbor runs its own behavior, so exploding neighbors explode too (chain reaction).
 * It runs the wrapped behavior (which removes the brick) first.
 */
public class ExplodingBrickStrategy implements CollisionStrategy {
    private final CollisionStrategy wrappedStrategy;
    private final Brick[][] bricksGrid;
    private final Sound explosionSound;

    /**
     * Creates the exploding brick behavior.
     *
     * @param wrappedStrategy The behavior to run first (removes and counts the brick).
     * @param bricksGrid      All bricks by [row][col].
     * @param explosionSound  The sound played when the brick explodes.
     */
    public ExplodingBrickStrategy(CollisionStrategy wrappedStrategy,
                                  Brick[][] bricksGrid,
                                  Sound explosionSound) {
        this.wrappedStrategy = wrappedStrategy;
        this.bricksGrid = bricksGrid;
        this.explosionSound = explosionSound;
    }

    /**
     * Runs the wrapped behavior, plays the explosion sound and breaks the 4 neighbors.
     *
     * @param thisObj  The brick that exploded.
     * @param otherObj The object that broke it.
     */
    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);
        explosionSound.play();
        int row = thisObj.getRow();
        int col = thisObj.getCol();
        breakBrickAt(row - 1, col, thisObj);
        breakBrickAt(row + 1, col, thisObj);
        breakBrickAt(row, col - 1, thisObj);
        breakBrickAt(row, col + 1, thisObj);
    }

    private void breakBrickAt(int row, int col, Brick cause) {
        boolean insideGrid = row >= 0 && row < bricksGrid.length
                && col >= 0 && col < bricksGrid[row].length;
        // triggerCollision ignores bricks that are already broken, which ends chain reactions.
        if (insideGrid && bricksGrid[row][col] != null) {
            bricksGrid[row][col].triggerCollision(cause);
        }
    }
}
