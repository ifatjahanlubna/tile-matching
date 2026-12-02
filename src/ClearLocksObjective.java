import java.util.Random;

/*
 This objective is complete when all lock tiles are broken.
 It places 8 lock tiles when the level starts.
 Lock tiles use obstacle state 2.
 Only active cells without obstacles can receive locks.
*/
public final class ClearLocksObjective implements Objective {
    private static final int LOCK_COUNT = 8;

    @Override
    public boolean isAchieved(LevelState state) {
        return state.countLocks() == 0;
    }

    @Override
    public String hudText(LevelState state) {
        int locks = state.countLocks();
        boolean done = locks == 0;
        return done ? "\u2714 All Locks Broken!" : "Objective: Clear all Locked tiles (" + locks + " left)";
    }

    @Override
    public void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random) {
        int placed = 0;
        int maxAttempts = 300;
        int attempts = 0;
        while (placed < LOCK_COUNT && attempts < maxAttempts) {
            attempts++;
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (shape[r][c] == 1 && obstacleState[r][c] == 0) {
                obstacleState[r][c] = 2;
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
