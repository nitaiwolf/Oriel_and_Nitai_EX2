package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Shows the player's lives as a row of hearts on the UI layer, one heart per life.
 */
public class GraphicLifeCounter extends GameObject implements LifeObserver {
    private static final float HEART_SPACING = 5f;
    private final GameObject[] hearts;
    private final GameObjectCollection gameObjects;
    private int displayedLives = 0;

    /**
     * Creates the hearts display and shows the initial number of lives.
     *
     * @param widgetTopLeftCorner Where the first heart is drawn.
     * @param heartDimensions     The size of each heart.
     * @param heartRenderable     The heart image.
     * @param gameObjects         The game's object collection, to add and remove hearts.
     * @param initialLives        The number of lives at the start of the game.
     * @param maxLives            The largest number of lives the player can have.
     */
    public GraphicLifeCounter(Vector2 widgetTopLeftCorner,
                              Vector2 heartDimensions,
                              Renderable heartRenderable,
                              GameObjectCollection gameObjects,
                              int initialLives,
                              int maxLives) {
        super(widgetTopLeftCorner, Vector2.ZERO, null);
        this.gameObjects = gameObjects;
        this.hearts = new GameObject[maxLives];
        for (int i = 0; i < maxLives; i++) {
            Vector2 position = widgetTopLeftCorner.add(
                    new Vector2(i * (heartDimensions.x() + HEART_SPACING), 0));
            hearts[i] = new GameObject(position, heartDimensions, heartRenderable);
        }
        onLifeChanged(initialLives);
    }

    /**
     * Adds or removes hearts so one heart is shown per life.
     *
     * @param currentLives The new number of lives.
     */
    @Override
    public void onLifeChanged(int currentLives) {
        if (currentLives <= 0) {
            return;
        }
        while (displayedLives < currentLives && displayedLives < hearts.length) {
            gameObjects.addGameObject(hearts[displayedLives], Layer.UI);
            displayedLives++;
        }
        while (displayedLives > currentLives) {
            displayedLives--;
            gameObjects.removeGameObject(hearts[displayedLives], Layer.UI);
        }
    }
}
