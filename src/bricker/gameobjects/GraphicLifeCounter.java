package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

public class GraphicLifeCounter extends GameObject implements LifeObserver {
    private static final float HEART_SPACING = 5f;
    private final GameObject[] hearts;
    private final GameObjectCollection gameObjects;
    private int displayedLives;

    public GraphicLifeCounter(Vector2 widgetTopLeftCorner,
                              Vector2 heartDimensions,
                              Renderable heartRenderable,
                              GameObjectCollection gameObjects,
                              int initialLives,
                              int maxLives) {
        super(widgetTopLeftCorner, Vector2.ZERO, null);
        this.gameObjects = gameObjects;
        this.hearts = new GameObject[maxLives];
        this.displayedLives = 0;

        for (int i = 0; i < maxLives; i++) {
            Vector2 position = widgetTopLeftCorner.add(
                    new Vector2(i * (heartDimensions.x() + HEART_SPACING), 0));
            hearts[i] = new GameObject(position, heartDimensions, heartRenderable);
        }

        onLifeChanged(initialLives);
    }

    @Override
    public void onLifeChanged(int currentLives) {
        if (currentLives <= 0) {
            return;
        }
        while (displayedLives < currentLives && displayedLives < hearts.length) {
            gameObjects.addGameObject(hearts[displayedLives], Layer.UI);
            displayedLives++;
        }
        while (displayedLives > currentLives && displayedLives > 0) {
            displayedLives--;
            gameObjects.removeGameObject(hearts[displayedLives], Layer.UI);
        }
    }
}