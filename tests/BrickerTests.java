import bricker.brick_strategies.*;
import bricker.gameobjects.*;
import bricker.main.BrickerGameManager;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.*;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import javax.sound.sampled.Clip;
import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;

/**
 * Tests for the Bricker game, without opening a window.
 * The real BrickerGameManager runs with a fake window, fake keyboard, and image/sound readers
 * that only check the asset file exists. Run from the repository root (see the test report).
 * Not part of the submission.
 */
public class BrickerTests {
    private static final float FRAME = 1 / 60f;
    private static int passed = 0;
    private static String currentTest = "";
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        // Setup and layout
        run("game starts with 8x7 bricks, 3 lives, ball and paddle", BrickerTests::testInitialState);
        run("all asset files used by the code exist", BrickerTests::testAssetsExist);
        run("bricks span wall to wall without overlapping", BrickerTests::testBrickLayout);
        run("custom grid sizes (1x1, 20x3) fit between the walls", BrickerTests::testCustomGrids);
        // Factory
        run("behavior odds: 1/2 basic, 1/8 each special", BrickerTests::testFactoryOdds);
        run("every brick in the game gets a valid behavior", BrickerTests::testBricksGetBehaviors);
        // Basic brick
        run("ball hitting a brick removes it, counts it, plays sound", BrickerTests::testBasicHit);
        run("two hits on one brick in a frame count once", BrickerTests::testDoubleHitCountsOnce);
        // Pucks
        run("puck brick releases 2 pucks at its center", BrickerTests::testPucksCreated);
        run("puck brick hit twice releases only 2 pucks", BrickerTests::testPucksDoubleHit);
        run("falling puck is removed and costs no life", BrickerTests::testPuckFallsNoLifeLost);
        // Extra paddle
        run("extra paddle appears at window center, paddle size", BrickerTests::testExtraPaddleCreated);
        run("only one extra paddle at a time", BrickerTests::testOnlyOneExtraPaddle);
        run("extra paddle moves with keys and stops at the walls", BrickerTests::testExtraPaddleMoves);
        run("extra paddle disappears after 4 hits, then can return", BrickerTests::testExtraPaddleFourHits);
        // Exploding brick
        run("exploding brick breaks 4 neighbors, not diagonals", BrickerTests::testExplosionNeighbors);
        run("chain reaction, each brick broken once", BrickerTests::testChainReaction);
        run("corner exploding brick stays inside the grid", BrickerTests::testCornerExplosion);
        run("exploded neighbor runs its own behavior (pucks)", BrickerTests::testExplosionTriggersSpecial);
        // Extra life
        run("heart falls straight down at speed 100", BrickerTests::testHeartFalls);
        run("heart collides only with the main paddle", BrickerTests::testHeartCollidesOnlyWithMainPaddle);
        run("caught heart gives a life, up to max 4", BrickerTests::testHeartGivesLifeUpToFour);
        run("missed heart is removed, no life", BrickerTests::testHeartMissed);
        // Game rules and lives display
        run("ball falling costs a life and resets the ball", BrickerTests::testBallFallCostsLife);
        run("losing all lives shows the lose dialog", BrickerTests::testLose);
        run("losing the main ball ends the game even with pucks", BrickerTests::testLoseWithPucksAlive);
        run("no bricks left shows the win dialog one frame later", BrickerTests::testWin);
        run("lives displays (number + hearts) follow the lives", BrickerTests::testLifeDisplays);

        System.out.println();
        System.out.println(passed + " passed, " + failures.size() + " failed");
        for (String f : failures) {
            System.out.println("FAILED: " + f);
        }
        System.exit(failures.isEmpty() ? 0 : 1);
    }

    // ---------------------------------------------------------------- setup and layout

    static void testInitialState() throws Exception {
        Game g = new Game(8, 7);
        check(g.bricksCounter().value() == 56, "bricks counter " + g.bricksCounter().value());
        check(g.count(Brick.class) == 56, "bricks in game " + g.count(Brick.class));
        for (Brick[] row : g.grid()) {
            for (Brick b : row) {
                check(b != null, "grid has an empty cell");
            }
        }
        check(g.lives() == 3, "lives " + g.lives());
        check(g.count(Ball.class) == 1, "balls " + g.count(Ball.class));
        Paddle paddle = g.mainPaddle();
        check(near(paddle.getCenter().x(), 350), "paddle x " + paddle.getCenter());
        check(near(paddle.getDimensions().x(), 100), "paddle width");
    }

    static void testAssetsExist() throws Exception {
        Game g = new Game(8, 7);
        for (String path : g.images.paths) {
            check(new File(path).isFile(), "missing image " + path);
        }
        for (String path : g.sounds.plays.keySet()) {
            check(new File(path).isFile(), "missing sound " + path);
        }
        check(g.images.paths.contains("assets/mockBall.png"), "puck image not loaded");
        check(g.sounds.plays.containsKey("assets/explosion.wav"), "explosion sound not loaded");
    }

    static void testBrickLayout() throws Exception {
        Game g = new Game(8, 7);
        for (Brick[] row : g.grid()) {
            check(near(row[0].getTopLeftCorner().x(), 10), "first brick x " + row[0].getTopLeftCorner());
            Brick last = row[row.length - 1];
            check(near(last.getTopLeftCorner().x() + last.getDimensions().x(), 690), "last brick edge");
            for (int c = 1; c < row.length; c++) {
                float prevRight = row[c - 1].getTopLeftCorner().x() + row[c - 1].getDimensions().x();
                check(row[c].getTopLeftCorner().x() >= prevRight, "bricks overlap in a row");
            }
        }
        check(g.grid()[0][0].getTopLeftCorner().y() >= 10, "top row under the top wall");
    }

    static void testCustomGrids() throws Exception {
        Game one = new Game(1, 1);
        Brick b = one.grid()[0][0];
        check(near(b.getCenter().x(), 350), "single brick centered, x " + b.getCenter().x());
        Game wide = new Game(20, 3);
        Brick[] row = wide.grid()[0];
        check(row[0].getTopLeftCorner().x() >= 10, "20 per row: left wall");
        check(row[19].getTopLeftCorner().x() + row[19].getDimensions().x() <= 690.01f, "20 per row: right wall");
        check(wide.bricksCounter().value() == 60, "20x3 counter");
    }

    // ---------------------------------------------------------------- factory

    static void testFactoryOdds() throws Exception {
        Game g = new Game(8, 7);
        BrickStrategyFactory factory = (BrickStrategyFactory) get(g.manager, "strategyFactory");
        CollisionStrategy basic = (CollisionStrategy) get(factory, "basicStrategy");
        Map<String, Integer> counts = new HashMap<>();
        int draws = 80_000;
        for (int i = 0; i < draws; i++) {
            CollisionStrategy s = factory.getStrategy();
            String name = s == basic ? "basic" : s.getClass().getSimpleName();
            counts.merge(name, 1, Integer::sum);
        }
        checkShare(counts, "basic", draws, 0.5);
        checkShare(counts, "PuckStrategy", draws, 0.125);
        checkShare(counts, "ExtraPaddleStrategy", draws, 0.125);
        checkShare(counts, "ExplodingBrickStrategy", draws, 0.125);
        checkShare(counts, "ExtraLifeStrategy", draws, 0.125);
        check(counts.size() == 5, "unexpected behaviors " + counts.keySet());
    }

    static void testBricksGetBehaviors() throws Exception {
        Game g = new Game(8, 7);
        Set<Class<?>> allowed = Set.of(BasicCollisionStrategy.class, PuckStrategy.class,
                ExtraPaddleStrategy.class, ExplodingBrickStrategy.class, ExtraLifeStrategy.class);
        for (Brick[] row : g.grid()) {
            for (Brick b : row) {
                Object s = get(b, "collisionStrategy");
                check(s != null && allowed.contains(s.getClass()), "bad behavior " + s);
                if (!(s instanceof BasicCollisionStrategy)) {
                    check(get(s, "wrappedStrategy") instanceof BasicCollisionStrategy,
                            "special behavior does not wrap the basic one");
                }
            }
        }
    }

    // ---------------------------------------------------------------- basic brick

    static void testBasicHit() throws Exception {
        Game g = new Game(8, 7);
        Brick brick = g.findBrick(BasicCollisionStrategy.class);
        g.hitWithNewBall(brick);
        check(!g.isInGame(brick), "brick still in the game");
        check(g.bricksCounter().value() == 55, "counter " + g.bricksCounter().value());
        check(g.sounds.count("assets/Bubble5_4.wav") == 1, "removal sound played "
                + g.sounds.count("assets/Bubble5_4.wav"));
    }

    static void testDoubleHitCountsOnce() throws Exception {
        Game g = new Game(8, 7);
        Brick brick = g.findBrick(BasicCollisionStrategy.class);
        g.addBallOver(brick);
        g.addBallOver(brick);
        g.step();
        check(g.bricksCounter().value() == 55, "counter " + g.bricksCounter().value());
        check(g.sounds.count("assets/Bubble5_4.wav") == 1, "sound played twice");
    }

    // ---------------------------------------------------------------- pucks

    static void testPucksCreated() throws Exception {
        Game g = new Game(8, 7);
        Brick brick = g.findBrick(PuckStrategy.class);
        brick.triggerCollision(g.ball());
        g.collection().update(0);
        List<Puck> pucks = g.all(Puck.class);
        check(pucks.size() == 2, "pucks " + pucks.size());
        for (Puck p : pucks) {
            check(near(p.getCenter().x(), brick.getCenter().x())
                    && near(p.getCenter().y(), brick.getCenter().y()), "puck not at brick center");
            check(near(p.getDimensions().x(), 15) && near(p.getDimensions().y(), 15),
                    "puck size " + p.getDimensions() + " (ball is 20, 3/4 is 15)");
            check(near(p.getVelocity().magnitude(), ballSpeed()), "puck speed " + p.getVelocity().magnitude());
            check(p.getVelocity().y() >= 0, "direction outside the course's snippet range");
        }
        check(g.bricksCounter().value() == 55, "brick not counted");
    }

    static void testPucksDoubleHit() throws Exception {
        Game g = new Game(8, 7);
        Brick brick = g.findBrick(PuckStrategy.class);
        brick.triggerCollision(g.ball());
        brick.triggerCollision(g.ball());
        g.collection().update(0);
        check(g.count(Puck.class) == 2, "pucks " + g.count(Puck.class));
    }

    static void testPuckFallsNoLifeLost() throws Exception {
        Game g = new Game(8, 7);
        Puck puck = new Puck(new Vector2(300, 520), new Vector2(15, 15), null,
                g.sounds.readSound("assets/blop.wav"), g.collection(), 500);
        g.collection().addGameObject(puck);
        g.ball().setCenter(new Vector2(350, 250));
        g.step();
        g.step();
        check(!g.isInGame(puck), "puck below window still in game");
        check(g.lives() == 3, "lives " + g.lives());
    }

    // ---------------------------------------------------------------- extra paddle

    static void testExtraPaddleCreated() throws Exception {
        Game g = new Game(8, 7);
        g.findBrick(ExtraPaddleStrategy.class).triggerCollision(g.ball());
        g.collection().update(0);
        List<ExtraPaddle> extras = g.all(ExtraPaddle.class);
        check(extras.size() == 1, "extra paddles " + extras.size());
        ExtraPaddle p = extras.get(0);
        check(near(p.getCenter().x(), 350) && near(p.getCenter().y(), 250), "position " + p.getCenter());
        check(near(p.getDimensions().x(), 100) && near(p.getDimensions().y(), 20), "size");
        check(g.activeExtraPaddles().value() == 1, "counter " + g.activeExtraPaddles().value());
    }

    static void testOnlyOneExtraPaddle() throws Exception {
        Game g = new Game(8, 7);
        CollisionStrategy s = g.extraPaddleStrategy();
        for (int i = 0; i < 3; i++) {
            s.onCollision(g.anyBrick(), g.ball());
        }
        g.collection().update(0);
        check(g.count(ExtraPaddle.class) == 1, "extra paddles " + g.count(ExtraPaddle.class));
        check(g.activeExtraPaddles().value() == 1, "counter " + g.activeExtraPaddles().value());
    }

    static void testExtraPaddleMoves() throws Exception {
        Game g = new Game(8, 7);
        g.extraPaddleStrategy().onCollision(g.anyBrick(), g.ball());
        g.collection().update(0);
        ExtraPaddle extra = g.all(ExtraPaddle.class).get(0);
        g.ball().setVelocity(Vector2.ZERO);
        g.ball().setCenter(new Vector2(350, 400));
        float startX = extra.getCenter().x();
        g.keys.add(KeyEvent.VK_RIGHT);
        for (int i = 0; i < 5; i++) { // a paddle starts moving one frame after the key press
            g.step();
        }
        check(extra.getCenter().x() > startX, "extra paddle did not move right");
        check(near(extra.getCenter().x() - startX, g.mainPaddle().getCenter().x() - 350),
                "extra paddle and main paddle moved different distances");
        for (int i = 0; i < 120; i++) {
            g.step();
        }
        float rightEdge = extra.getTopLeftCorner().x() + extra.getDimensions().x();
        check(rightEdge <= 690.01f, "extra paddle went past the right wall: " + rightEdge);
        g.keys.clear();
    }

    static void testExtraPaddleFourHits() throws Exception {
        Game g = new Game(8, 7);
        CollisionStrategy s = g.extraPaddleStrategy();
        s.onCollision(g.anyBrick(), g.ball());
        g.collection().update(0);
        ExtraPaddle extra = g.all(ExtraPaddle.class).get(0);
        GameObject ball = g.ball();
        for (int i = 0; i < 3; i++) {
            extra.onCollisionEnter(ball, null);
        }
        g.collection().update(0);
        check(g.isInGame(extra), "removed before the 4th hit");
        extra.onCollisionEnter(ball, null);
        extra.onCollisionEnter(ball, null); // a 5th hit in the same frame
        g.collection().update(0);
        check(!g.isInGame(extra), "still in game after 4 hits");
        check(g.activeExtraPaddles().value() == 0, "counter " + g.activeExtraPaddles().value());
        s.onCollision(g.anyBrick(), g.ball());
        g.collection().update(0);
        check(g.count(ExtraPaddle.class) == 1, "a new extra paddle could not appear");
    }

    // ---------------------------------------------------------------- exploding brick

    static void testExplosionNeighbors() {
        Grid grid = new Grid(3, 3);
        grid.makeExploding(1, 1);
        grid.at(1, 1).triggerCollision(null);
        check(grid.brokenPattern().equals(".X.|XXX|.X."), "broken " + grid.brokenPattern());
        check(grid.explosions == 1, "explosion sounds " + grid.explosions);
    }

    static void testChainReaction() {
        Grid grid = new Grid(3, 4);
        grid.makeExploding(0, 0);
        grid.makeExploding(0, 1);
        grid.makeExploding(1, 1);
        grid.at(0, 0).triggerCollision(null);
        grid.at(0, 0).triggerCollision(null);
        check(grid.brokenPattern().equals("XXX.|XXX.|.X.."), "broken " + grid.brokenPattern());
        check(grid.basicRuns == 7, "bricks removed " + grid.basicRuns + " (expected 7)");
        check(grid.explosions == 3, "explosion sounds " + grid.explosions);
    }

    static void testCornerExplosion() {
        Grid grid = new Grid(2, 2);
        grid.makeExploding(1, 1);
        grid.at(1, 1).triggerCollision(null);
        check(grid.brokenPattern().equals(".X|XX"), "broken " + grid.brokenPattern());
    }

    static void testExplosionTriggersSpecial() throws Exception {
        Game g = new Game(8, 7);
        Brick[][] grid = g.grid();
        BrickStrategyFactory factory = (BrickStrategyFactory) get(g.manager, "strategyFactory");
        CollisionStrategy basic = (CollisionStrategy) get(factory, "basicStrategy");
        Sound sound = g.sounds.readSound("assets/explosion.wav");
        // A small grid inside the real game: an exploding brick next to a puck brick.
        PuckStrategy puckStrategy = (PuckStrategy) get(g.findBrick(PuckStrategy.class), "collisionStrategy");
        Brick[][] mini = new Brick[1][2];
        mini[0][0] = new Brick(grid[0][0].getTopLeftCorner(), Vector2.ONES, null,
                new ExplodingBrickStrategy(basic, mini, sound), 0, 0);
        mini[0][1] = new Brick(grid[0][1].getTopLeftCorner(), Vector2.ONES, null, puckStrategy, 0, 1);
        int before = g.count(Puck.class);
        mini[0][0].triggerCollision(g.ball());
        g.collection().update(0);
        check(g.count(Puck.class) == before + 2, "neighbor's pucks not released");
    }

    // ---------------------------------------------------------------- extra life

    static void testHeartFalls() throws Exception {
        Game g = new Game(8, 7);
        Brick brick = g.findBrick(ExtraLifeStrategy.class);
        brick.triggerCollision(g.ball());
        g.collection().update(0);
        List<Heart> hearts = g.all(Heart.class);
        check(hearts.size() == 1, "hearts " + hearts.size());
        Heart h = hearts.get(0);
        check(near(h.getCenter().x(), brick.getCenter().x())
                && near(h.getCenter().y(), brick.getCenter().y()), "heart not at brick center");
        check(near(h.getVelocity().x(), 0) && near(h.getVelocity().y(), 100), "velocity " + h.getVelocity());
        check(near(h.getDimensions().x(), 20), "heart size " + h.getDimensions());
    }

    static void testHeartCollidesOnlyWithMainPaddle() throws Exception {
        Game g = new Game(8, 7);
        g.extraPaddleStrategy().onCollision(g.anyBrick(), g.ball());
        g.findBrick(PuckStrategy.class).triggerCollision(g.ball());
        g.findBrick(ExtraLifeStrategy.class).triggerCollision(g.ball());
        g.collection().update(0);
        Heart h = g.all(Heart.class).get(0);
        check(h.shouldCollideWith(g.mainPaddle()), "does not collide with the main paddle");
        check(!h.shouldCollideWith(g.all(ExtraPaddle.class).get(0)), "collides with the extra paddle");
        check(!h.shouldCollideWith(g.ball()), "collides with the ball");
        check(!h.shouldCollideWith(g.all(Puck.class).get(0)), "collides with a puck");
        check(!h.shouldCollideWith(g.anyBrick()), "collides with a brick");
    }

    static void testHeartGivesLifeUpToFour() throws Exception {
        Game g = new Game(8, 7);
        g.ball().setVelocity(Vector2.ZERO);
        g.ball().setCenter(new Vector2(100, 250));
        for (int i = 0; i < 2; i++) {
            Heart h = g.dropHeartOnPaddle();
            g.step();
            check(!g.isInGame(h), "caught heart still in game");
        }
        check(g.lives() == 4, "lives " + g.lives() + " (expected max 4)");
    }

    static void testHeartMissed() throws Exception {
        Game g = new Game(8, 7);
        g.ball().setVelocity(Vector2.ZERO);
        g.ball().setCenter(new Vector2(100, 250));
        Heart h = new Heart(new Vector2(600, 490), new Vector2(20, 20), null, g.collection(),
                g.mainPaddle(), g.manager::updateLives, 500);
        g.collection().addGameObject(h);
        for (int i = 0; i < 30; i++) {
            g.step();
        }
        check(!g.isInGame(h), "missed heart still in game");
        check(g.lives() == 3, "lives " + g.lives());
    }

    // ---------------------------------------------------------------- game rules

    static void testBallFallCostsLife() throws Exception {
        Game g = new Game(8, 7);
        g.ball().setCenter(new Vector2(350, 510));
        g.ball().setVelocity(Vector2.ZERO);
        g.step();
        check(g.lives() == 2, "lives " + g.lives());
        check(near(g.ball().getCenter().x(), 350) && near(g.ball().getCenter().y(), 250),
                "ball not reset to the center");
        check(near(g.ball().getVelocity().magnitude(), (float) Math.sqrt(2) * ballSpeed()),
                "ball speed after reset");
        check(g.window.dialogs.isEmpty(), "dialog opened too early");
    }

    static void testLose() throws Exception {
        Game g = new Game(8, 7);
        for (int i = 0; i < 3; i++) {
            g.ball().setCenter(new Vector2(350, 510));
            g.step();
        }
        check(g.window.dialogs.equals(List.of("You Lose! Play again?")), "dialogs " + g.window.dialogs);
        check(g.window.closed, "window not closed after answering No");
    }

    static void testLoseWithPucksAlive() throws Exception {
        Game g = new Game(8, 7);
        g.findBrick(PuckStrategy.class).triggerCollision(g.ball());
        g.collection().update(0);
        set(g.manager, "lives", 1);
        g.ball().setCenter(new Vector2(350, 510));
        g.step();
        check(g.count(Puck.class) > 0, "test setup: pucks should still be flying");
        check(g.window.dialogs.equals(List.of("You Lose! Play again?")), "dialogs " + g.window.dialogs);
    }

    static void testWin() throws Exception {
        Game g = new Game(2, 1);
        g.ball().setVelocity(Vector2.ZERO);
        g.ball().setCenter(new Vector2(350, 250));
        for (Brick b : g.grid()[0]) {
            g.collection().removeGameObject(b, Layer.STATIC_OBJECTS);
            g.bricksCounter().decrement();
        }
        g.step();
        check(g.window.dialogs.isEmpty(), "win dialog did not wait one frame");
        g.window.answer = true;
        g.step();
        check(g.window.dialogs.equals(List.of("You win! Play again?")), "dialogs " + g.window.dialogs);
        check(g.window.resets == 1, "game not reset after answering Yes");
    }

    static void testLifeDisplays() throws Exception {
        Game g = new Game(8, 7);
        NumericLifeCounter numeric = g.all(NumericLifeCounter.class).get(0);
        GraphicLifeCounter graphic = g.all(GraphicLifeCounter.class).get(0);
        check(shownNumber(numeric).equals("3") && shownHearts(graphic) == 3, "start");
        g.manager.updateLives(1);
        check(shownNumber(numeric).equals("4") && shownHearts(graphic) == 4, "after +1");
        g.manager.updateLives(1);
        check(shownNumber(numeric).equals("4") && shownHearts(graphic) == 4, "above max");
        g.manager.updateLives(-3);
        check(shownNumber(numeric).equals("1") && shownHearts(graphic) == 1, "after -3");
    }

    // ================================================================ helpers

    /** A real BrickerGameManager running with a fake window, keyboard and asset readers. */
    static class Game {
        final BrickerGameManager manager;
        final FakeWindow window = new FakeWindow();
        final Set<Integer> keys = new HashSet<>();
        final RecordingImages images;
        final RecordingSounds sounds;

        Game(int bricksPerRow, int rows) throws Exception {
            manager = new BrickerGameManager("test", new Vector2(700, 500), bricksPerRow, rows);
            set(manager, "gameGUIComponent", allocateWithoutConstructor(GameGUIComponent.class));
            WindowController controller = window.proxy();
            MessageHandler messages = new MessageHandler(controller);
            window.messages = messages;
            images = new RecordingImages(messages);
            sounds = new RecordingSounds(messages);
            UserInputListener input = (UserInputListener) Proxy.newProxyInstance(
                    UserInputListener.class.getClassLoader(), new Class<?>[]{UserInputListener.class},
                    (p, m, a) -> m.getName().equals("isKeyPressed") ? keys.contains((Integer) a[0])
                            : defaultValue(m.getReturnType()));
            manager.initializeGame(images, sounds, input, controller);
            collection().update(0);
        }

        /** One game frame, then apply the additions/removals it requested. */
        void step() throws Exception {
            manager.update(FRAME);
            collection().update(0);
        }

        GameObjectCollection collection() throws Exception {
            Method m = GameManager.class.getDeclaredMethod("gameObjects");
            m.setAccessible(true);
            return (GameObjectCollection) m.invoke(manager);
        }

        Brick[][] grid() throws Exception { return (Brick[][]) get(manager, "bricksGrid"); }
        Counter bricksCounter() throws Exception { return (Counter) get(manager, "bricksCounter"); }
        Counter activeExtraPaddles() throws Exception { return (Counter) get(manager, "activeExtraPaddles"); }
        int lives() throws Exception { return (int) get(manager, "lives"); }
        Ball ball() throws Exception { return (Ball) get(manager, "ball"); }
        Paddle mainPaddle() throws Exception { return (Paddle) get(manager, "mainPaddle"); }
        Brick anyBrick() throws Exception { return grid()[0][0]; }

        <T> List<T> all(Class<T> type) throws Exception {
            List<T> result = new ArrayList<>();
            for (GameObject obj : collection()) {
                if (obj.getClass() == type) {
                    result.add(type.cast(obj));
                }
            }
            return result;
        }

        int count(Class<?> type) throws Exception { return all(type).size(); }

        boolean isInGame(GameObject obj) throws Exception {
            for (GameObject o : collection()) {
                if (o == obj) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Returns an unbroken brick with this behavior. The grid is random, so if there is
         * none, the last brick is replaced by one with this behavior (same place, same count).
         */
        Brick findBrick(Class<?> strategyType) throws Exception {
            for (Brick[] row : grid()) {
                for (Brick b : row) {
                    if (get(b, "collisionStrategy").getClass() == strategyType && !b.isBroken()) {
                        return b;
                    }
                }
            }
            BrickStrategyFactory factory = (BrickStrategyFactory) get(manager, "strategyFactory");
            CollisionStrategy strategy = factory.getStrategy();
            while (strategy.getClass() != strategyType) {
                strategy = factory.getStrategy();
            }
            Brick[] lastRow = grid()[grid().length - 1];
            int col = lastRow.length - 1;
            Brick old = lastRow[col];
            Brick replacement = new Brick(old.getTopLeftCorner(), old.getDimensions(), null,
                    strategy, old.getRow(), col);
            collection().removeGameObject(old, Layer.STATIC_OBJECTS);
            collection().addGameObject(replacement, Layer.STATIC_OBJECTS);
            collection().update(0);
            lastRow[col] = replacement;
            return replacement;
        }

        CollisionStrategy extraPaddleStrategy() throws Exception {
            return (CollisionStrategy) get(findBrick(ExtraPaddleStrategy.class), "collisionStrategy");
        }

        void addBallOver(Brick brick) throws Exception {
            Ball b = new Ball(Vector2.ZERO, new Vector2(20, 20), null, sounds.readSound("assets/blop.wav"));
            b.setCenter(brick.getCenter());
            b.setVelocity(new Vector2(0, -300));
            collection().addGameObject(b);
        }

        void hitWithNewBall(Brick brick) throws Exception {
            addBallOver(brick);
            step();
        }

        Heart dropHeartOnPaddle() throws Exception {
            Heart h = new Heart(Vector2.ZERO, new Vector2(20, 20), null, collection(), mainPaddle(),
                    manager::updateLives, 500);
            h.setCenter(mainPaddle().getCenter());
            collection().addGameObject(h);
            collection().update(0);
            return h;
        }
    }

    /** A plain brick grid (no game) for explosion tests. Basic bricks only count their runs. */
    static class Grid {
        final Brick[][] bricks;
        final Sound explosionSound;
        int basicRuns = 0;
        int explosions = 0;
        final CollisionStrategy basic = (b, o) -> basicRuns++;

        Grid(int rows, int cols) {
            bricks = new Brick[rows][cols];
            explosionSound = new Sound(new Clip[0]) {
                @Override
                public void play() {
                    explosions++;
                }
            };
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    bricks[r][c] = new Brick(Vector2.ZERO, Vector2.ONES, null, basic, r, c);
                }
            }
        }

        void makeExploding(int r, int c) {
            bricks[r][c] = new Brick(Vector2.ZERO, Vector2.ONES, null,
                    new ExplodingBrickStrategy(basic, bricks, explosionSound), r, c);
        }

        Brick at(int r, int c) { return bricks[r][c]; }

        String brokenPattern() {
            StringJoiner rows = new StringJoiner("|");
            for (Brick[] row : bricks) {
                StringBuilder sb = new StringBuilder();
                for (Brick b : row) {
                    sb.append(b.isBroken() ? 'X' : '.');
                }
                rows.add(sb);
            }
            return rows.toString();
        }
    }

    /** Records which images are read and returns no image (nothing is drawn in tests). */
    static class RecordingImages extends ImageReader {
        final Set<String> paths = new HashSet<>();

        RecordingImages(MessageHandler messages) { super(messages); }

        @Override
        public ImageRenderable readImage(String path, boolean isTopLeftPixelTransparency) {
            paths.add(path);
            return null;
        }
    }

    /** Returns silent sounds that count how many times each file was played. */
    static class RecordingSounds extends SoundReader {
        final Map<String, Integer> plays = new HashMap<>();

        RecordingSounds(MessageHandler messages) { super(messages); }

        @Override
        public Sound readSound(String path) {
            plays.putIfAbsent(path, 0);
            return new Sound(new Clip[0]) {
                @Override
                public void play() {
                    plays.merge(path, 1, Integer::sum);
                }
            };
        }

        int count(String path) { return plays.getOrDefault(path, 0); }
    }

    /** A window that records dialogs and answers them with a fixed answer. */
    static class FakeWindow {
        final List<String> dialogs = new ArrayList<>();
        boolean answer = false;
        boolean closed = false;
        int resets = 0;
        MessageHandler messages;

        WindowController proxy() {
            return (WindowController) Proxy.newProxyInstance(
                    WindowController.class.getClassLoader(), new Class<?>[]{WindowController.class},
                    (p, m, a) -> switch (m.getName()) {
                        case "getWindowDimensions" -> new Vector2(700, 500);
                        case "messages" -> messages;
                        case "openYesNoDialog" -> {
                            dialogs.add((String) a[0]);
                            yield answer;
                        }
                        case "closeWindow" -> {
                            closed = true;
                            yield null;
                        }
                        case "resetGame" -> {
                            resets++;
                            yield null;
                        }
                        default -> defaultValue(m.getReturnType());
                    });
        }
    }

    // ---------------------------------------------------------------- small utilities

    interface Test {
        void run() throws Exception;
    }

    static void run(String name, Test test) {
        currentTest = name;
        int failuresBefore = failures.size();
        try {
            test.run();
        } catch (Throwable t) {
            StackTraceElement where = t.getStackTrace().length > 0 ? t.getStackTrace()[0] : null;
            failures.add(name + ": " + t + " at " + where);
        }
        if (failures.size() == failuresBefore) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            System.out.println("FAIL  " + name);
        }
    }

    static void check(boolean ok, String message) {
        if (!ok) {
            failures.add(currentTest + ": " + message);
        }
    }

    static void checkShare(Map<String, Integer> counts, String name, int total, double expected) {
        double share = counts.getOrDefault(name, 0) / (double) total;
        check(Math.abs(share - expected) < 0.01,
                String.format("%s share %.3f, expected %.3f", name, share, expected));
    }

    /** The game's BALL_SPEED constant, so the tests follow any speed change. */
    static float ballSpeed() throws Exception {
        Field f = BrickerGameManager.class.getDeclaredField("BALL_SPEED");
        f.setAccessible(true);
        return f.getFloat(null);
    }

    static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.01f;
    }

    static String shownNumber(NumericLifeCounter counter) throws Exception {
        // The library builds the drawn text only when drawing, so read the stored string.
        return (String) get(get(counter, "textRenderable"), "str");
    }

    static int shownHearts(GraphicLifeCounter counter) throws Exception {
        return (int) get(counter, "displayedLives");
    }

    static Object get(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    static void set(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the superclass
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** The game needs a GUI component only to add mouse listeners; an empty one is enough. */
    static Object allocateWithoutConstructor(Class<?> type) throws Exception {
        Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Object unsafe = f.get(null);
        return unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, type);
    }

    static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        return null;
    }
}
