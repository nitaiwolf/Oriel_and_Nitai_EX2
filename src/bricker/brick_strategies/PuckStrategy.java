package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import bricker.gameobjects.Constants;
import bricker.gameobjects.Puck;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.Random;

public class PuckStrategy  implements CollisionStrategy{
    private static final int NUM_PUCKS = 2;

    private final CollisionStrategy wrappedStrategy;
    private final GameObjectCollection gameObjects;
    private final Renderable puckImage;
    private final Sound collisionSound;
    private final Vector2 puckDimensions;
    private final float ballSpeed;
    private final float windowHeight;
    private final Random random;

    public PuckStrategy(CollisionStrategy wrappedStrategy, GameObjectCollection gameObjects, Renderable puckImage, Sound collisionSound, Vector2 puckDimensions, float ballSpeed, float windowHeight, Random random) {
        this.wrappedStrategy = wrappedStrategy;
        this.gameObjects = gameObjects;
        this.puckImage = puckImage;
        this.collisionSound = collisionSound;
        this.puckDimensions = puckDimensions;
        this.ballSpeed = ballSpeed;
        this.windowHeight = windowHeight;
        this.random = random;
    }

    @Override
    public void onCollision(Brick thisObj, GameObject  otherObj) {
        wrappedStrategy.onCollision(thisObj, otherObj);
        Vector2 brickCenter = thisObj.getCenter();
        for (int i = 0; i < NUM_PUCKS; i++) {
            Puck puck = new Puck(
                    Vector2.ZERO,
                    puckDimensions,
                    puckImage,
                    collisionSound,
                    gameObjects,
                    windowHeight);
            puck.setCenter(brickCenter);

            double angle = random.nextDouble() * Math.PI;
            float velocityX = (float) Math.cos(angle) * ballSpeed;
            float velocityY = (float) Math.sin(angle) * ballSpeed;
            puck.setVelocity(new Vector2(velocityX, velocityY));

            gameObjects.addGameObject(puck, Constants.BALLS_LAYER);
        }
    }
}

