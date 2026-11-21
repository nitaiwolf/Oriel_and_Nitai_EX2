# Bricker – Test Report

**Date:** 21.11.2026
**Result:** 28 of 28 tests pass. The suite was run 20 times in a row with no failures.

## How the tests work

The tests are in `tests/BrickerTests.java`. They are not part of the submission.

They run the real `BrickerGameManager` without opening a window. A fake window answers the "Play again?" dialogs and records them. A fake keyboard lets a test "hold" the arrow keys. Images and sounds are not really loaded: the tests only record which files the code asks for, and count how many times each sound plays.

The tests move the game forward frame by frame, the same way the real game loop does. Collisions are found by the real game engine.

## How to run them

From the repository root, in PowerShell:

```powershell
javac -encoding UTF-8 -d out/test -cp lib/DanoGameLab/DanoGameLab.jar (Get-ChildItem src, tests -Recurse -Filter *.java | ForEach-Object FullName)
java -cp "out/test;lib/DanoGameLab/DanoGameLab.jar" BrickerTests
```

It prints PASS or FAIL for each test, then a summary.

## What is tested

**Setup.** The game starts with 8×7 bricks, 3 lives, one ball and the paddle at the bottom center. Every image and sound file the code uses exists in `assets/`. Each row of bricks reaches from the left wall to the right wall, and bricks never overlap. A 1×1 grid is centered, and a 20×3 grid still fits between the walls.

**Choosing behaviors.** Out of 80,000 draws from the factory, about 1/2 are basic and about 1/8 are each special behavior (each within 1%). Every brick in a real game gets one of the five behaviors, and every special behavior wraps the basic one.

**Basic brick.** When the ball hits a brick, the brick disappears, the brick counter goes down by one, and the sound plays once. When two balls hit the same brick in the same frame, it is still counted once.

**Pucks.** A puck brick releases exactly 2 pucks at its center. Each puck is 15×15 (3/4 of the ball) and moves at the ball's speed. Hitting the brick twice still gives only 2 pucks. A puck that falls below the window is removed and does not cost a life.

**Extra paddle.** It appears at the window center (350, 250) with the same size as the main paddle. Only one can exist at a time. It moves with the arrow keys, the same distance as the main paddle, and stops at the right wall. It disappears after 4 hits, and after that a new one can appear.

**Exploding brick.** It breaks the 4 neighbors above, below, left and right, but not the diagonals. A chain of 3 exploding bricks breaks exactly the right 7 bricks, each one only once, with 3 explosion sounds. A brick in the corner does not reach outside the grid. A neighbor with its own behavior runs it (for example, a puck neighbor releases pucks).

**Extra life.** The heart starts at the brick's center and falls straight down at speed 100. It collides only with the main paddle: not the extra paddle, the ball, pucks or bricks. Catching hearts raises the lives from 3 to 4, and never above 4. A heart that is missed is removed and gives nothing.

**Game rules.** When the ball falls, the player loses a life and the ball returns to the center. After 3 falls the "You Lose! Play again?" dialog opens, and answering No closes the window. Losing the main ball ends the game even while pucks are still flying. When no bricks are left, "You win! Play again?" opens one frame later, and answering Yes restarts the game. The number and the hearts on screen always match the lives (3 → 4 → 4 → 1).

## What is not tested

The tests do not draw anything or play real sound, so they cannot show how the game looks or sounds. Please still play the game once from IntelliJ.

They also do not run the course presubmit. That has to be done after building the `ex2` jar.

## Code cleanup done before testing

- Removed the `W` key that let you win instantly.
- Removed the `println` in `BasicCollisionStrategy` and its unused `BrickerGameManager` import.
- Deleted the empty `Constants` class. Nothing used it.
- Replaced the Hebrew comments with English ones, or removed them.
- Gave names to the magic numbers in the game manager: window size, and the positions of the life counters.
- Added Javadoc to every class and every public method, and fixed Javadoc that was cut off in `Ball`, `Paddle` and `ExtraPaddle`.
- Shortened long comments. Each comment that is left explains *why*, not *what*.

## Code made simpler

- **`BrickStrategyFactory.getStrategy`:** one `switch` with a `default` for basic, instead of an `if` plus a `switch`.
- **`ExplodingBrickStrategy`:** four calls to a small `breakBrickAt(row, col)` method, instead of a table of offsets and a loop.
- **`PuckStrategy`:** builds the puck's velocity in one line from the angle.
- **`BrickerGameManager.resetBall`:** picks each direction with one line (`random.nextBoolean() ? speed : -speed`). It also uses one `Random` for the whole game instead of a new one each time.
- **`BrickerGameManager.updateLives`:** the extra `lives > 0` check was removed, because both displays already ignore 0.
- The `inputListener` field in the game manager was removed. It was only used by the `W` key.

## Things to know for answers.pdf

- **Question 4 (API changes):** `Brick` got two new public methods, `isBroken()` and `triggerCollision(GameObject)`. They are needed so an exploding brick can break its neighbors, and so a brick never breaks twice.
- **Differences from the UML:** the `Constants` class was deleted, because no class needed it. `Heart`, `ExtraLifeStrategy` and the factory have one extra field, `mainPaddle`, so the heart can check that it hit the main paddle without `instanceof`.
