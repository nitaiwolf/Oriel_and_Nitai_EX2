package bricker.gameobjects;

/**
 * Something that reacts when the player's number of lives changes (Observer pattern).
 */
public interface LifeObserver {
    /**
     * Called every time the number of lives changes.
     *
     * @param currentLives The new number of lives.
     */
    void onLifeChanged(int currentLives);
}
