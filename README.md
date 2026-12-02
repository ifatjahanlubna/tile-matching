# Tile Matching Game

A match-3 style puzzle game built in Java, using Swing for the UI and custom Java 2D rendering instead of any external game engine. I built this for my Software Project Lab 1 (SPL-1) course.

The goal is to practice OOP design in a real project instead of a toy example - interfaces and polymorphism for objectives and constraints, a builder-based level catalog, encapsulated game state, and a UI layer that isn't just default Swing components thrown on a JFrame.

## What it does

It's a fruit and food themed tile matcher (apples, pizza, burgers, cupcakes, and so on) with 15 levels split across three difficulty tiers - Easy, Normal, and Hard, five levels each. Progress is tracked per level and unlocks sequentially as you clear them.

Each level can have a different win condition - reach a score, clear all the ice-covered tiles, break the locked tiles, or clear every obstacle on the board - and you're working against either a timer or a limited number of moves, depending on the level.

Difficulty isn't just a label - it actually scales the numbers:

| Difficulty | Time | Moves | Target Score | Obstacles |
|---|---|---|---|---|
| Easy | +30% | +30% | -25% | none |
| Normal | standard | standard | standard | some |
| Hard | -25% | -25% | +30% | more, and tougher |

Obstacle tiles come in two flavors: ice tiles that break after one adjacent match, and chained/locked tiles that need two.

The board is built so you never start a level already sitting on a match - the generator checks for that before the level even loads.

## Project structure

```
src/
  WelcomeScreen.java    title screen, difficulty picker (contains main)
  LevelWindow.java      level select screen, grouped by difficulty
                        (also holds GameController, which opens/advances levels)
  PlayScreen.java       the game screen - matching, cascades, animations
                        (also holds LevelState, a snapshot objectives inspect)
  LevelCatalog.java     all 15 level definitions, plus LevelConfig and its Builder
  Objective.java        interface for win conditions
    ScoreObjective, CollectObjective, ClearIceObjective,
    ClearLocksObjective, ClearAllObstaclesObjective
  Constraint.java       interface for level limits
    TimerConstraint, MovesConstraint
  GameProgress.java     unlocked levels and current difficulty
  UIComponents.java     colors, fonts, vector icons, dialogs, rounded button
  *.png                 tile art
```

Levels are data, not subclasses. Each level in `LevelCatalog` is a `LevelConfig` built with a builder: a board shape, a tile set, one `Constraint` (timer or moves) and one `Objective`. `PlayScreen` only talks to the `Objective` and `Constraint` interfaces, so it never checks which kind it has. Adding a new win condition means writing one new `Objective` class, and adding a level means adding one entry to the catalog.

## Requirements

- JDK 11 or newer

## Running it

Clone the repo and compile from the project root (on Windows use `;` instead of `:` in the classpath):

```bash
git clone https://github.com/ifatjahanlubna/tile-matching-game.git
cd tile-matching-game
javac -d bin src/*.java
java -cp bin:src WelcomeScreen
```

In IntelliJ, open the folder, mark `src` as the sources root, and run `WelcomeScreen`.

## Notes

This is built for a university lab course, so don't expect production-grade error handling everywhere - but the OOP structure (Objective/Constraint interfaces, builder-based level catalog, centralized progress tracking) is the actual point of the assignment and is where most of the design effort went.

## Author

Ifat Jahan Lubna - SPL-1, 3rd Semester, Software Engineering# tile-matching-game
