import java.awt.Color;
import java.awt.Window;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/*
 Stores the settings for all 15 levels.

 There are two board shapes in the game:
 - FULL_8X8 is used by Levels 1 to 14.
 - CLIPPED_CORNERS is used by Level 15.

 Each shape is created once and shared by the levels that use it.
 The string rows are converted into an int[][] array by parseShape().

 All timers, moves, scores, images, and colors are kept the same
 as they were in the original level classes.

 */
public final class LevelCatalog {
    private static final int[][] FULL_8X8 = LevelConfig.parseShape(new String[]{
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111"
    });

    private static final int[][] CLIPPED_CORNERS = LevelConfig.parseShape(new String[]{
            "01111110",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "11111111",
            "01111110"
    });

    private static final String[] FRUITS_7 = {
            "/apple.png","/mango.png","/grape.png","/pineapple.png",
            "/strawberry.png","/orange.png","/banana.png"
    };
    private static final String[] FRUITS_CHERRY = {
            "/cherry.png","/apple.png","/mango.png","/grape.png",
            "/strawberry.png","/orange.png","/banana.png"
    };
    private static final String[] FOOD_APPLE = {
            "/apple.png","/banana.png","/pancake.png",
            "/pizza.png","/cake.png","/donuts.png","/ice cream.png"
    };
    private static final String[] FRUITS_6 = {
            "/apple.png","/orange.png","/mango.png",
            "/grape.png","/strawberry.png","/banana.png"
    };
    private static final String[] FRUITS_6B = {
            "/apple.png","/mango.png","/grape.png",
            "/pineapple.png","/strawberry.png","/orange.png"
    };
    private static final String[] ORANGE_6 = {
            "/orange.png","/apple.png","/mango.png",
            "/grape.png","/strawberry.png","/banana.png"
    };
    private static final String[] JUNK_FOOD_6 = {
            "/pizza.png","/burger.png","/french fries.png",
            "/sandwich.png","/hot dog.png","/cookies.png"
    };
    private static final String[] SWEETS_6 = {
            "/donuts.png","/cake.png","/cupcake.png",
            "/ice cream.png","/apple pie.png","/pancake.png"
    };

    public static final LevelCatalog INSTANCE = new LevelCatalog();

    private final Map<Integer, LevelConfig> configs;

    private LevelCatalog() {
        Map<Integer, LevelConfig> map = new LinkedHashMap<>();

        // Level 1 — Easy, Timer 60s, Score ≥ 600
        map.put(1, LevelConfig.builder(1, "Score Rush")
                .shape(FULL_8X8).points(10).images(FRUITS_7)
                .gridBackground(Color.BLACK).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(60))
                .objective(() -> new ScoreObjective(600))
                .build());

        // Level 2 — Easy, Moves 25, Score ≥ 600
        map.put(2, LevelConfig.builder(2, "Score Rush, tighter")
                .shape(FULL_8X8).points(10).images(FRUITS_7)
                .gridBackground(Color.BLUE).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(25))
                .objective(() -> new ScoreObjective(600))
                .build());

        // Level 3 — Easy, Timer 50s, Collect 12 Cherries
        map.put(3, LevelConfig.builder(3, "Collect Cherries")
                .shape(FULL_8X8).points(10).images(FRUITS_CHERRY)
                .gridBackground(Color.RED).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(50))
                .objective(() -> new CollectObjective("/cherry.png", 12))
                .build());

        // Level 4 — Easy, Moves 20, Clear Ice
        map.put(4, LevelConfig.builder(4, "Clear the Ice")
                .shape(FULL_8X8).points(10).images(FRUITS_7)
                .gridBackground(Color.CYAN).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(20))
                .objective(() -> new ClearIceObjective())
                .build());

        // Level 5 — Easy, Timer 45s, Collect 12 Apples
        map.put(5, LevelConfig.builder(5, "Collect Apples")
                .shape(FULL_8X8).points(10).images(FOOD_APPLE)
                .gridBackground(Color.PINK).topGap(80).swapDelayMs(300)
                .constraint(() -> new TimerConstraint(45))
                .objective(() -> new CollectObjective("/apple.png", 12))
                .build());

        // Level 6 — Normal, Moves 22, Score ≥ 700
        map.put(6, LevelConfig.builder(6, "Score Rush 700")
                .shape(FULL_8X8).points(10).images(FRUITS_6)
                .gridBackground(Color.ORANGE).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(22))
                .objective(() -> new ScoreObjective(700))
                .build());

        // Level 7 — Normal, Timer 40s, Clear Locks
        map.put(7, LevelConfig.builder(7, "Break the Locks")
                .shape(FULL_8X8).points(10).images(FRUITS_6B)
                .gridBackground(Color.DARK_GRAY).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(40))
                .objective(() -> new ClearLocksObjective())
                .build());

        // Level 8 — Normal, Moves 18, Collect 12 Oranges
        map.put(8, LevelConfig.builder(8, "Collect Oranges")
                .shape(FULL_8X8).points(10).images(ORANGE_6)
                .gridBackground(Color.MAGENTA).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(18))
                .objective(() -> new CollectObjective("/orange.png", 12))
                .build());

        // Level 9 — Normal, Timer 35s, Score ≥ 650
        map.put(9, LevelConfig.builder(9, "Speed Score 650")
                .shape(FULL_8X8).points(10).images(FRUITS_6B)
                .gridBackground(Color.BLUE).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(35))
                .objective(() -> new ScoreObjective(650))
                .build());

        // Level 10 — Normal, Moves 20, Clear All Obstacles
        map.put(10, LevelConfig.builder(10, "Clear Obstacles")
                .shape(FULL_8X8).points(10).images(FRUITS_7)
                .gridBackground(Color.CYAN).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(20))
                .objective(() -> new ClearAllObstaclesObjective())
                .build());

        // Level 11 — Hard, Timer 30s, Score ≥ 500
        map.put(11, LevelConfig.builder(11, "Speed Score 500")
                .shape(FULL_8X8).points(10).images(FRUITS_6B)
                .gridBackground(Color.YELLOW).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(30))
                .objective(() -> new ScoreObjective(500))
                .build());

        // Level 12 — Hard, Moves 15, Collect 15 Pizza
        map.put(12, LevelConfig.builder(12, "Collect Pizza")
                .shape(FULL_8X8).points(10).images(JUNK_FOOD_6)
                .gridBackground(Color.RED).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(15))
                .objective(() -> new CollectObjective("/pizza.png", 15))
                .build());

        // Level 13 — Hard, Timer 25s, Clear All Obstacles
        map.put(13, LevelConfig.builder(13, "Clear Board")
                .shape(FULL_8X8).points(10).images(FRUITS_6B)
                .gridBackground(Color.GRAY).topGap(100).swapDelayMs(400)
                .constraint(() -> new TimerConstraint(25))
                .objective(() -> new ClearAllObstaclesObjective())
                .build());

        // Level 14 — Hard, Moves 16, Score ≥ 550
        map.put(14, LevelConfig.builder(14, "Score Rush 550")
                .shape(FULL_8X8).points(10).images(JUNK_FOOD_6)
                .gridBackground(Color.ORANGE).topGap(100).swapDelayMs(400)
                .constraint(() -> new MovesConstraint(16))
                .objective(() -> new ScoreObjective(550))
                .build());

        // Level 15 — Hard, Timer 20s, Collect 15 Donuts
        map.put(15, LevelConfig.builder(15, "Final Boss Donuts")
                .shape(CLIPPED_CORNERS).points(10).images(SWEETS_6)
                .gridBackground(Color.MAGENTA).topGap(80).swapDelayMs(300)
                .constraint(() -> new TimerConstraint(20))
                .objective(() -> new CollectObjective("/donuts.png", 15))
                .customWinMessage(score ->
                        "CONGRATULATIONS!\nYou defeated the Final Boss and passed ALL 15 Levels!"
                        + "\nScore: " + score
                        + "\nDifficulty: " + GameProgress.getDifficulty().getLabel()
                        + "\nThank you for playing Tile-Matching!")
                .customWinOptions(new String[]{"Play Again", "Level Menu", "Quit"})
                .build());

        this.configs = Collections.unmodifiableMap(map);
    }

    public LevelConfig get(int levelNumber) {
        LevelConfig cfg = configs.get(levelNumber);
        if (cfg == null)
            throw new IllegalArgumentException("No level config for number: " + levelNumber);
        return cfg;
    }

    public int count() { return configs.size(); }
}

// Stores the settings for one level
class LevelConfig {
    private final int levelNumber;
    private final String levelName;
    private final int[][] shape;
    private final int points;
    private final String[] availableImages;
    private final Color gridBackground;
    private final int topGap;
    private final int swapDelayMs;
    private final Supplier<Constraint> constraintSupplier;
    private final Supplier<Objective>  objectiveSupplier;
    private final Function<Integer, String> customWinMessage;
    private final String[] customWinOptions;

    private LevelConfig(Builder b) {
        this.levelNumber        = b.levelNumber;
        this.levelName          = b.levelName;
        this.shape              = b.shape;
        this.points             = b.points;
        this.availableImages    = b.availableImages;
        this.gridBackground     = b.gridBackground;
        this.topGap             = b.topGap;
        this.swapDelayMs        = b.swapDelayMs;
        this.constraintSupplier = b.constraintSupplier;
        this.objectiveSupplier  = b.objectiveSupplier;
        this.customWinMessage   = b.customWinMessage;
        this.customWinOptions   = b.customWinOptions;
    }

    public int         getLevelNumber()        { return levelNumber; }
    public String      getLevelName()          { return levelName; }
    public int[][]     getShape()              { return shape; }
    public int         getPoints()             { return points; }
    public String[]    getAvailableImages()    { return availableImages; }
    public Color       getGridBackground()     { return gridBackground; }
    public int         getTopGap()             { return topGap; }
    public int         getSwapDelayMs()        { return swapDelayMs; }
    public Constraint  createConstraint()      { return constraintSupplier.get(); }
    public Objective   createObjective()       { return objectiveSupplier.get(); }
    public Function<Integer, String> getCustomWinMessage() { return customWinMessage; }
    public String[]    getCustomWinOptions()   { return customWinOptions; }

    public static int[][] parseShape(String[] rows) {
        int[][] shape = new int[rows.length][];
        for (int r = 0; r < rows.length; r++) {
            shape[r] = new int[rows[r].length()];
            for (int c = 0; c < rows[r].length(); c++) {
                shape[r][c] = rows[r].charAt(c) - '0';
            }
        }
        return shape;
    }

    public static Builder builder(int levelNumber, String levelName) {
        return new Builder(levelNumber, levelName);
    }

    // Holds the values while a level configuration is being prepared.
    public static final class Builder {
        private final int levelNumber;
        private final String levelName;
        private int[][] shape;
        private int points = 10;
        private String[] availableImages;
        private Color gridBackground = Color.BLACK;
        private int topGap = 100;
        private int swapDelayMs = 400;
        private Supplier<Constraint> constraintSupplier;
        private Supplier<Objective>  objectiveSupplier;
        private Function<Integer, String> customWinMessage;
        private String[] customWinOptions;

        private Builder(int levelNumber, String levelName) {
            this.levelNumber = levelNumber;
            this.levelName   = levelName;
        }

        public Builder shape(int[][] shape)                          { this.shape              = shape;              return this; }
        public Builder points(int points)                            { this.points             = points;             return this; }
        public Builder images(String[] images)                       { this.availableImages    = images;             return this; }
        public Builder gridBackground(Color color)                   { this.gridBackground     = color;              return this; }
        public Builder topGap(int topGap)                            { this.topGap             = topGap;             return this; }
        public Builder swapDelayMs(int ms)                           { this.swapDelayMs        = ms;                 return this; }
        public Builder constraint(Supplier<Constraint> supplier)     { this.constraintSupplier = supplier;           return this; }
        public Builder objective(Supplier<Objective> supplier)       { this.objectiveSupplier  = supplier;           return this; }
        public Builder customWinMessage(Function<Integer,String> fn) { this.customWinMessage   = fn;                 return this; }
        public Builder customWinOptions(String[] options)            { this.customWinOptions   = options;            return this; }

        public LevelConfig build() {
            if (shape == null)              throw new IllegalStateException("shape is required");
            if (constraintSupplier == null) throw new IllegalStateException("constraint is required");
            if (objectiveSupplier  == null) throw new IllegalStateException("objective is required");
            if (availableImages    == null) throw new IllegalStateException("images are required");
            return new LevelConfig(this);
        }
    }
}
