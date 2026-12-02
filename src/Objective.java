import java.util.Random;

/*
 Defines the methods used by all level objectives.
 -
 Each objective manages its own progress and board setup.
 -
 This allows different objectives to work without using
 a type enum or switch statement.
 -
 The available objective types are:
 - ScoreObjective
 - CollectObjective
 - ClearIceObjective
 - ClearLocksObjective
 - ClearAllObstaclesObjective
 */
public interface Objective {
    boolean isAchieved(LevelState state);

    String hudText(LevelState state);

    void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random);

    void onTileCleared(String imagePath);

    void reset();
}
