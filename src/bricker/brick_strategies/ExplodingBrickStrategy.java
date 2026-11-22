package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.gui.Sound;


public class ExplodingBrickStrategy implements CollisionStrategy {
    private static final int[][] DIRECTIONS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};
    private final CollisionStrategy wrappedStrategy;
    private final Brick[][] bricksGrid;
    private final Sound explosionSound;


    public ExplodingBrickStrategy(CollisionStrategy wrappedStrategy, Brick[][] bricksGrid, Sound explosionSound) {
        this.wrappedStrategy = wrappedStrategy;
        this.bricksGrid = bricksGrid;
        this.explosionSound = explosionSound;
    }

    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);

        explosionSound.play();
        int row = thisObj.getRow();
        int col = thisObj.getCol();
        for (int[] direction : DIRECTIONS) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];
            if (bricksGrid[newRow][newCol] != null &&
                    newCol >= 0 && newCol < bricksGrid[newRow].length &&
                    newRow >= 0 && newRow < bricksGrid.length) {
                bricksGrid[newRow][newCol].triggerCollision(thisObj);
            }
        }
    }
}
