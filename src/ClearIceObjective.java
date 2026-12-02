import java.util.Random;

/*
 This objective is complete when all ice tiles are cleared.
 It places 10 ice tiles when the level starts.
 Only active cells without obstacles can receive ice.
*/
public final class ClearIceObjective implements Objective {
    private static final int ICE_COUNT = 10;

    @Override
    public boolean isAchieved(LevelState state) {
        return state.countIce() == 0;
    }

    @Override
    public String hudText(LevelState state) {
        int ice = state.countIce();
        boolean done = ice == 0;
        return done ? "\u2714 All Ice Cleared!" : "Objective: Clear all Ice tiles (" + ice + " left)";
    }

    @Override
    public void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random) {
        int placed = 0;
        int maxAttempts = 300;
        int attempts = 0;
        while (placed < ICE_COUNT && attempts < maxAttempts) {
            attempts++;
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (shape[r][c] == 1 && obstacleState[r][c] == 0) {
                obstacleState[r][c] = 1;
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
