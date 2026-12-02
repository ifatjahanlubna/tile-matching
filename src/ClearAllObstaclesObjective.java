import java.util.Random;

/*
 This objective is complete when all ice and lock tiles are cleared.
 It places 12 obstacles when the level starts.
 The obstacle type is chosen randomly for each cell.
 This uses the same logic as the old CLEAR_ALL_OBSTACLES case.
 Both ice and lock tiles count as obstacles.
*/
public final class ClearAllObstaclesObjective implements Objective {
    private static final int OBSTACLE_COUNT = 12;

    @Override
    public boolean isAchieved(LevelState state) {
        return state.countObstacles() == 0;
    }

    @Override
    public String hudText(LevelState state) {
        int obs = state.countObstacles();
        boolean done = obs == 0;
        return done ? "\u2714 Board Cleared!" : "Objective: Clear all obstacles (" + obs + " left)";
    }

    @Override
    public void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random) {
        int placed = 0;
        int maxAttempts = 300;
        int attempts = 0;
        while (placed < OBSTACLE_COUNT && attempts < maxAttempts) {
            attempts++;
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (shape[r][c] == 1 && obstacleState[r][c] == 0) {
                obstacleState[r][c] = random.nextBoolean() ? 2 : 1;
                placed++;
            }
        }
    }

    @Override
    public void onTileCleared(String imagePath) {
    }

    @Override
    public void reset() {
    }
}
