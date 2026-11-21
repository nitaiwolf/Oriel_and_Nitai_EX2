package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Shows the player's lives as a number: green for 3 or more, yellow for 2, red for 1.
 */
public class NumericLifeCounter extends GameObject implements LifeObserver {
    private static final int GREEN_MIN_LIVES = 3;
    private static final int YELLOW_LIVES = 2;
    private final TextRenderable textRenderable;

    /**
     * Creates the number display and shows the initial number of lives.
     *
     * @param topLeftCorner Where the number is drawn.
     * @param dimensions    The size of the number.
     * @param initialLives  The number of lives at the start of the game.
     */
    public NumericLifeCounter(Vector2 topLeftCorner, Vector2 dimensions, int initialLives) {
        super(topLeftCorner, dimensions, null);
        this.textRenderable = new TextRenderable(Integer.toString(initialLives));
        this.renderer().setRenderable(textRenderable);
        updateDisplay(initialLives);
    }

    /**
     * Shows the new number of lives in the matching color.
     *
     * @param currentLives The new number of lives.
     */
    @Override
    public void onLifeChanged(int currentLives) {
        if (currentLives <= 0) {
            return;
        }
        updateDisplay(currentLives);
    }

    private void updateDisplay(int lives) {
        textRenderable.setString(Integer.toString(lives));
        if (lives >= GREEN_MIN_LIVES) {
            textRenderable.setColor(Color.green);
        } else if (lives == YELLOW_LIVES) {
            textRenderable.setColor(Color.yellow);
        } else {
            textRenderable.setColor(Color.red);
        }
    }
}
