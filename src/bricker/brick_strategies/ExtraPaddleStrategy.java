package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Constants;
import bricker.gameobjects.ExtraPaddle;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

public class ExtraPaddleStrategy implements CollisionStrategy{
    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable paddleImage;
    private final UserInputListener inputListener;
    private final Counter activeExtraPaddles;
    private final Vector2 extraPaddleCenter;
    private final Vector2 paddleDimensions;
    private final Vector2 xBounds;

    public ExtraPaddleStrategy(CollisionStrategy wrappedStrategy, GameObjectCollection gameObjects, Renderable paddleImage, UserInputListener inputListener, Counter activeExtraPaddles, Vector2 extraPaddleCenter, Vector2 paddleDimensions, Vector2 xBounds) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.paddleImage = paddleImage;
        this.inputListener = inputListener;
        this.activeExtraPaddles = activeExtraPaddles;
        this.extraPaddleCenter = extraPaddleCenter;
        this.paddleDimensions = paddleDimensions;
        this.xBounds = xBounds;
    }

    @Override
    public void onCollision(Brick thisObj, GameObject otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);

        if (activeExtraPaddles.value() == 0) {
            activeExtraPaddles.increment();
            ExtraPaddle extraPaddle = new ExtraPaddle(
                    Vector2.ZERO,
                    paddleDimensions,
                    paddleImage,
                    inputListener,
                    xBounds.x(),
                    xBounds.y(),
                    gameObjects,
                    activeExtraPaddles);
            extraPaddle.setCenter(extraPaddleCenter);
            gameObjects.addGameObject(extraPaddle, Constants.EXTRA_PADDLE_LAYER);
        }
    }
}
