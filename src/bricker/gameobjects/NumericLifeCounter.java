package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import java.awt.Color;

public class NumericLifeCounter extends GameObject implements LifeObserver {
    private final TextRenderable textRenderable;

    public NumericLifeCounter(Vector2 topLeftCorner, Vector2 dimensions, int initialLives) {
        super(topLeftCorner, dimensions, null);
        this.textRenderable = new TextRenderable(Integer.toString(initialLives));
        this.renderer().setRenderable(textRenderable);
        updateDisplay(initialLives);
    }

    @Override
    public void onLifeChanged(int currentLives) {
        if (currentLives <= 0) {
            return;
        }
        updateDisplay(currentLives);
    }

    private void updateDisplay(int lives) {
        textRenderable.setString(Integer.toString(lives));
        if (lives >= 3) {
            textRenderable.setColor(Color.green);
        } else if (lives == 2) {
            textRenderable.setColor(Color.yellow);
        } else {
            textRenderable.setColor(Color.red);
        }
    }
}