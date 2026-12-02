import java.util.Random;

/*
 This objective is complete when the required number of items is collected.
 It keeps track of how many matching tiles have been cleared.
 The target item is identified by its image path.
 The collected count is stored in this class.
 This replaces the old collection counter in AbstractLevel.
 The counter increases when a matching tile is cleared.
 The objective is complete when the target count is reached.
 No obstacles are placed for this objective.
 The collected count is reset when the level restarts.
*/

public final class CollectObjective implements Objective {
    private final String ingredientPath;
    private final int targetCount;
    private int collected;

    public CollectObjective(String ingredientPath, int targetCount) {
        this.ingredientPath = ingredientPath;
        this.targetCount = targetCount;
        this.collected = 0;
    }

    public String getIngredientPath() {
        return ingredientPath;
    }

    @Override
    public boolean isAchieved(LevelState state) {
        return collected >= targetCount;
    }

    @Override
    public String hudText(LevelState state) {
        boolean done = collected >= targetCount;
        String name = ingredientDisplayName(ingredientPath);
        int shown = Math.min(collected, targetCount);
        return (done ? "\u2714 " : "") + "Objective: Collect " + targetCount
                + " " + name + " (" + shown + "/" + targetCount + ")";
    }

    @Override
    public void prepareBoard(int[][] obstacleState, int[][] shape, int rows, int cols, Random random) {
    }

    @Override
    public void onTileCleared(String imagePath) {
        if (ingredientPath != null && ingredientPath.equals(imagePath)) {
            collected++;
        }
    }

    @Override
    public void reset() {
        collected = 0;
    }

    private static String ingredientDisplayName(String imagePath) {
        if (imagePath == null) return "Item";
        String file = imagePath.substring(imagePath.lastIndexOf('/') + 1).replace(".png", "");
        file = Character.toUpperCase(file.charAt(0)) + file.substring(1);
        if (!file.endsWith("s") && !file.endsWith("es") && !file.contains(" ")) {
            file += "s";
        }
        return file;
    }
}
