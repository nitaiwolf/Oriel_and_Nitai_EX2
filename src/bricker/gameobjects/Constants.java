package bricker.gameobjects;

import danogl.collisions.Layer;

public class Constants {
    /**
     * pay attention not to collision with the constants from LayerClass
     */
    public static final int MAIN_PADDLE_LAYER = Layer.DEFAULT;
    public static final int BALLS_LAYER = Layer.DEFAULT + 1;
    public static final int EXTRA_PADDLE_LAYER = Layer.DEFAULT + 2;
    public static final int HEARTS_LAYER = Layer.DEFAULT + 3;
}
