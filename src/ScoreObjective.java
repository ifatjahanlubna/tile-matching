import java.util.Random;

/*
 Win condition: accumulate at least passScore points.
 Difficulty scaling of the required score lives here; the level
 constructor no longer needs to know about it.
 Anything related to score thresholds is handled in this class.
 */
public final class ScoreObjective implements Objective {
    private final int passScore;

    public ScoreObjective(int targetScore) {
        GameProgress.Difficulty diff = GameProgress.getDifficulty();
        this.passScore = (targetScore > 0)
                ? (int) Math.round(targetScore * diff.getScoreMultiplier())
                : 0;
    }

    public int getPassScore() {
        return passScore;
    }

    @Override
    public boolean isAchieved(LevelState state) {
        return state.getScore() >= passScore;
    }

    @Override
    public String hudText(LevelState state) {
        int score = state.getScore();
        boolean done = score >= passScore;
        return (done ? "\u2714 " : "") + "Objective: Score \u2265 " + passScore
                + " (" + score + "/" + passScore + ")";
    }

    @Override
    public void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random) {
    }

    @Override
    public void onTileCleared(String imagePath) {
    }

    @Override
    public void reset() {
    }
}
