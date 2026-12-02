import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.Random;

/*
  Main game screen used for all 15 levels.
  Gets the level settings from LevelConfig and handles the game.
 */
public final class PlayScreen extends JFrame implements ActionListener {
    private final LevelConfig config;
    private final GameController controller;

    private final Constraint constraint;
    private final Objective  objective;

    private final int      levelNumber;
    private final String   levelName;
    private final int[][]  shape;
    private final int      rows;
    private final int      cols;
    private final int      points;
    private final String[] availableImages;

    private int     score      = 0;
    private int     selectedRow = -1;
    private int     selectedCol = -1;
    private boolean animating  = false;

    private int[][] obstacleState;
    private int[][] dropYOffset;
    private float[][] tileOpacity;
    private float boardAlpha = 0.0f;

    private JLabel timeInfo;
    private JLabel scoreLabel;
    private JLabel movesLabel;
    private JPanel objectivesHud;
    private UIComponents.RoundedButton restart;
    private UIComponents.RoundedButton exit;
    private UIComponents.RoundedButton menu;
    private JPanel gridPanel;
    private JLabel[][] tiles;
    private String[][] imagePaths;

    private final Random random = new Random();

    public PlayScreen(LevelConfig config, GameController controller) {
        this.config     = config;
        this.controller = controller;

        this.levelNumber     = config.getLevelNumber();
        this.levelName       = config.getLevelName();
        this.shape           = config.getShape();
        this.rows            = shape.length;
        this.cols            = shape[0].length;
        this.points          = config.getPoints();
        this.availableImages = config.getAvailableImages();

        this.constraint = config.createConstraint();
        this.objective  = config.createObjective();

        this.tiles        = new JLabel[rows][cols];
        this.imagePaths   = new String[rows][cols];
        this.obstacleState = new int[rows][cols];
        this.tileOpacity  = new float[rows][cols];
        this.dropYOffset  = new int[rows][cols];

        initUI();
        populateGridWithoutMatches();
        objective.prepareBoard(obstacleState, shape, rows, cols, random);
        applyObstacleTooltips();
        updateObjectivesHUD();

        wireConstraintCallbacks();
        constraint.start();

        startEntranceAnimation();
        setVisible(true);
    }

    private void openNextScreen() {
        controller.advance(levelNumber, this);
    }

    private void wireConstraintCallbacks() {
        if (constraint instanceof TimerConstraint) {
            TimerConstraint tc = (TimerConstraint) constraint;
            tc.setOnExpired(this::checkGameEndConditions);
            tc.setOnTick(remaining -> {
                if (timeInfo != null) {
                    timeInfo.setText(constraint.hudText());
                    if (remaining <= 10) {
                        timeInfo.setForeground(UIComponents.ACCENT_ROSE);
                        timeInfo.setIcon(UIComponents.createTimerIcon(20, UIComponents.ACCENT_ROSE));
                    }
                }
            });
        } else if (constraint instanceof MovesConstraint) {
            MovesConstraint mc = (MovesConstraint) constraint;
            mc.setOnConsume(remaining -> {
                if (movesLabel != null) {
                    movesLabel.setText(constraint.hudText());
                    if (remaining <= 5) {
                        movesLabel.setForeground(UIComponents.ACCENT_ROSE);
                        movesLabel.setIcon(UIComponents.createMoveIcon(18, UIComponents.ACCENT_ROSE));
                    }
                }
            });
        }
    }

    private boolean isGoalAchieved() {
        return objective.isAchieved(makeLevelState());
    }

    private LevelState makeLevelState() {
        return new LevelState(score, obstacleState, shape);
    }

    private void applyObstacleTooltips() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c] != null) {
                    if (obstacleState[r][c] == 2)
                        tiles[r][c].setToolTipText("Chained Padlock! Match adjacent tiles to break");
                    else if (obstacleState[r][c] == 1)
                        tiles[r][c].setToolTipText("Frozen Ice! Match adjacent tiles to break");
                }
            }
        }
    }

    private String winMessage() {
        if (config.getCustomWinMessage() != null) {
            return config.getCustomWinMessage().apply(score);
        }
        return "Level Passed: " + levelName + "\nScore: " + score
                + "\n" + constraint.summaryLine()
                + "\nDifficulty: " + GameProgress.getDifficulty().getLabel();
    }

    private String[] winOptions() {
        if (config.getCustomWinOptions() != null) {
            return config.getCustomWinOptions();
        }
        return new String[]{"Play Again", "Next Level", "Quit"};
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 820);
        setResizable(false);
        setLocationRelativeTo(null);
        setTitle("Tile Matching - L" + levelNumber + ": " + levelName
                + " (" + GameProgress.getDifficulty().getLabel() + ")");

        JPanel mainContent = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                GradientPaint bg = new GradientPaint(0, 0, UIComponents.BG_DARK_TOP,
                        0, getHeight(), UIComponents.BG_DARK_BOTTOM);
                g2.setPaint(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JPanel topHeaderArea = new JPanel(new BorderLayout());
        topHeaderArea.setOpaque(false);

        JPanel topHud = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                g2.setColor(UIComponents.HUD_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UIComponents.CARD_BORDER);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        topHud.setPreferredSize(new Dimension(800, 52));
        topHud.setOpaque(false);

        JLabel levelLabel = new JLabel("LVL " + levelNumber);
        levelLabel.setFont(UIComponents.FONT_HEADER);
        levelLabel.setForeground(UIComponents.ACCENT_CYAN);
        topHud.add(createPillBadge(levelLabel, 85, 36));

        GameProgress.Difficulty diff = GameProgress.getDifficulty();
        JLabel diffLabel = new JLabel(diff.getLabel());
        diffLabel.setFont(UIComponents.FONT_SMALL);
        diffLabel.setForeground(diff == GameProgress.Difficulty.HARD   ? UIComponents.ACCENT_ROSE :
                                diff == GameProgress.Difficulty.EASY   ? UIComponents.ACCENT_EMERALD
                                                                        : UIComponents.ACCENT_PURPLE_START);
        topHud.add(createPillBadge(diffLabel, 80, 36));

        if (constraint instanceof MovesConstraint) {
            movesLabel = new JLabel(constraint.hudText());
            movesLabel.setFont(UIComponents.FONT_BODY);
            movesLabel.setForeground(UIComponents.TEXT_PRIMARY);
            movesLabel.setIcon(UIComponents.createMoveIcon(18, UIComponents.ACCENT_CYAN));
            movesLabel.setIconTextGap(4);
            topHud.add(createPillBadge(movesLabel, 130, 36));
        } else {
            timeInfo = new JLabel(constraint.hudText());
            timeInfo.setFont(UIComponents.FONT_HEADER);
            timeInfo.setForeground(UIComponents.TEXT_PRIMARY);
            timeInfo.setIcon(UIComponents.createTimerIcon(20, UIComponents.ACCENT_CYAN));
            timeInfo.setIconTextGap(4);
            topHud.add(createPillBadge(timeInfo, 100, 36));
        }

        int passScore = (objective instanceof ScoreObjective)
                ? ((ScoreObjective) objective).getPassScore() : 0;
        scoreLabel = new JLabel(passScore > 0
                ? "Score: " + score + " / " + passScore
                : "Score: " + score);
        scoreLabel.setFont(UIComponents.FONT_BODY);
        scoreLabel.setForeground(UIComponents.ACCENT_GOLD);
        scoreLabel.setIcon(UIComponents.createScoreIcon(18, UIComponents.ACCENT_GOLD));
        scoreLabel.setIconTextGap(4);
        topHud.add(createPillBadge(scoreLabel, passScore > 0 ? 190 : 130, 36));

        topHeaderArea.add(topHud, BorderLayout.NORTH);

        objectivesHud = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        objectivesHud.setOpaque(false);
        objectivesHud.setPreferredSize(new Dimension(800, 36));
        topHeaderArea.add(objectivesHud, BorderLayout.SOUTH);

        mainContent.add(topHeaderArea, BorderLayout.NORTH);

        JPanel gridWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        gridWrapper.setOpaque(false);

        gridPanel = new JPanel(new GridLayout(rows, cols, 4, 4));
        gridPanel.setOpaque(false);
        gridPanel.setPreferredSize(new Dimension(600, 580));

        gridWrapper.add(gridPanel);
        mainContent.add(gridWrapper, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                g2.setColor(UIComponents.HUD_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UIComponents.CARD_BORDER);
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        };
        bottomBar.setPreferredSize(new Dimension(800, 55));
        bottomBar.setOpaque(false);

        restart = new UIComponents.RoundedButton("Restart", UIComponents.BTN_SECONDARY_BASE, UIComponents.BTN_SECONDARY_HOVER,
                UIComponents.TEXT_PRIMARY, UIComponents.createRestartIcon(18, UIComponents.TEXT_PRIMARY));
        restart.setPreferredSize(new Dimension(140, 38));
        restart.setFont(UIComponents.FONT_BUTTON);
        restart.setCornerRadius(19);
        restart.addActionListener(this);
        bottomBar.add(restart);

        menu = new UIComponents.RoundedButton("Menu", UIComponents.BTN_SECONDARY_BASE, UIComponents.BTN_SECONDARY_HOVER,
                UIComponents.TEXT_PRIMARY, UIComponents.createMenuIcon(18, UIComponents.TEXT_PRIMARY));
        menu.setPreferredSize(new Dimension(140, 38));
        menu.setFont(UIComponents.FONT_BUTTON);
        menu.setCornerRadius(19);
        menu.addActionListener(this);
        bottomBar.add(menu);

        exit = new UIComponents.RoundedButton("Exit", UIComponents.BTN_SECONDARY_BASE, UIComponents.BTN_SECONDARY_HOVER,
                UIComponents.TEXT_PRIMARY, UIComponents.createExitIcon(18, UIComponents.TEXT_PRIMARY));
        exit.setPreferredSize(new Dimension(140, 38));
        exit.setFont(UIComponents.FONT_BUTTON);
        exit.setCornerRadius(19);
        exit.addActionListener(this);
        bottomBar.add(exit);

        mainContent.add(bottomBar, BorderLayout.SOUTH);
        add(mainContent);
    }

    private void updateObjectivesHUD() {
        if (objectivesHud == null) return;
        objectivesHud.removeAll();

        LevelState state = makeLevelState();
        String text = objective.hudText(state);
        boolean done = objective.isAchieved(state);

        Color fg;
        if (objective instanceof ClearIceObjective) {
            fg = done ? UIComponents.ACCENT_EMERALD : UIComponents.ACCENT_CYAN;
        } else if (objective instanceof ClearLocksObjective || objective instanceof ClearAllObstaclesObjective) {
            fg = done ? UIComponents.ACCENT_EMERALD : UIComponents.ACCENT_ROSE;
        } else {
            fg = done ? UIComponents.ACCENT_EMERALD : UIComponents.TEXT_PRIMARY;
        }

        JLabel l = new JLabel(text);
        l.setFont(UIComponents.FONT_BODY);
        l.setForeground(fg);
        objectivesHud.add(createPillBadge(l, 340, 28));

        objectivesHud.revalidate();
        objectivesHud.repaint();
    }

    private JPanel createPillBadge(JLabel contentLabel, int width, int height) {
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, (height - 24) / 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                g2.setColor(UIComponents.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), height, height);
                g2.setColor(UIComponents.CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, height, height);
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(width, height));
        badge.add(contentLabel);
        return badge;
    }

    private void populateGridWithoutMatches() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tileOpacity[r][c] = 1.0f;
                dropYOffset[r][c] = 0;
                if (shape[r][c] == 1) {
                    String imagePath;
                    do {
                        imagePath = availableImages[random.nextInt(availableImages.length)];
                    } while (createsInitialMatch(r, c, imagePath));

                    imagePaths[r][c] = imagePath;
                    JLabel tile = createTileLabel(r, c, imagePath);
                    tile.addMouseListener(new TileClickListener(r, c));
                    tiles[r][c] = tile;
                    gridPanel.add(tile);
                } else {
                    JLabel socket = new JLabel() {
                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            UIComponents.enableGraphicsAntialiasing(g2);
                            g2.setColor(new Color(15, 23, 42, 100));
                            g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 16, 16);
                            g2.dispose();
                        }
                    };
                    socket.setOpaque(false);
                    gridPanel.add(socket);
                    tiles[r][c] = null;
                    imagePaths[r][c] = null;
                    obstacleState[r][c] = 0;
                }
            }
        }
    }

    private boolean createsInitialMatch(int r, int c, String imagePath) {
        if (c >= 2 && imagePaths[r][c-1] != null && imagePaths[r][c-2] != null
                && imagePaths[r][c-1].equals(imagePath) && imagePaths[r][c-2].equals(imagePath))
            return true;
        if (r >= 2 && imagePaths[r-1][c] != null && imagePaths[r-2][c] != null
                && imagePaths[r-1][c].equals(imagePath) && imagePaths[r-2][c].equals(imagePath))
            return true;
        return false;
    }

    private void startEntranceAnimation() {
        animating = true;
        boardAlpha = 0.0f;
        javax.swing.Timer animTimer = new javax.swing.Timer(25, null);
        animTimer.addActionListener(e -> {
            boardAlpha += 0.1f;
            if (boardAlpha >= 1.0f) { boardAlpha = 1.0f; animTimer.stop(); animating = false; }
            gridPanel.repaint();
        });
        animTimer.start();
    }

    private JLabel createTileLabel(int r, int c, String imagePath) {
        JLabel tile = new JLabel(resizedIcon(imagePath), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                if (dropYOffset[r][c] != 0) g2.translate(0, dropYOffset[r][c]);
                float a = boardAlpha * tileOpacity[r][c];
                if (a < 1.0f)
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                            Math.max(0.0f, Math.min(1.0f, a))));

                int state = obstacleState[r][c];
                int w = getWidth(), h = getHeight();

                if (state == 2) {
                    g2.setColor(new Color(30, 41, 59, 220));
                    g2.fillRoundRect(0, 0, w, h, 16, 16);
                    g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(new Color(71, 85, 105, 180));
                    g2.drawLine(6, 6, w-6, h-6); g2.drawLine(w-6, 6, 6, h-6);
                    g2.setColor(new Color(226, 232, 240, 240));
                    g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(6, 6, w-6, h-6); g2.drawLine(w-6, 6, 6, h-6);
                    int cx = w/2, cy = h/2;
                    g2.setColor(new Color(241, 245, 249)); g2.setStroke(new BasicStroke(3.5f));
                    g2.drawArc(cx-10, cy-14, 20, 18, 0, 180);
                    GradientPaint lg = new GradientPaint(cx-12, cy-4, new Color(250,204,21), cx+12, cy+16, new Color(202,138,4));
                    g2.setPaint(lg); g2.fillRoundRect(cx-13, cy-4, 26, 20, 8, 8);
                    g2.setColor(new Color(161,98,7)); g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(cx-13, cy-4, 26, 20, 8, 8);
                    g2.setColor(new Color(15,23,42));
                    g2.fillOval(cx-3, cy+1, 6, 6); g2.fillRect(cx-2, cy+4, 4, 6);
                } else if (state == 1) {
                    g2.setColor(new Color(186, 230, 253, 220));
                    g2.fillRoundRect(0, 0, w, h, 16, 16);
                    g2.setColor(new Color(255,255,255,220)); g2.setStroke(new BasicStroke(2.2f));
                    g2.drawLine(8, 12, w-12, h-16);
                    g2.drawLine(w/2, 8, w/2+10, h-10);
                    g2.drawLine(10, h/2, w-10, h/2+6);
                } else {
                    g2.setColor(new Color(255, 255, 255, 240));
                    g2.fillRoundRect(0, 0, w, h, 16, 16);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tile.setOpaque(false);
        tile.setBorder(createTileBorder(r, c, false));
        return tile;
    }

    private Border createTileBorder(int r, int c, boolean selected) {
        return new Border() {
            @Override
            public void paintBorder(Component comp, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                float a = boardAlpha * tileOpacity[r][c];
                if (a < 1.0f)
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                            Math.max(0.0f, Math.min(1.0f, a))));
                if (selected) {
                    g2.setColor(new Color(239,68,68)); g2.setStroke(new BasicStroke(4.0f));
                    g2.drawRoundRect(x+1, y+1, width-3, height-3, 16, 16);
                    g2.setColor(new Color(254,226,226,220)); g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(x+3, y+3, width-7, height-7, 12, 12);
                } else if (obstacleState[r][c] == 1) {
                    g2.setColor(new Color(56,189,248)); g2.setStroke(new BasicStroke(2.2f));
                    g2.drawRoundRect(x+1, y+1, width-3, height-3, 16, 16);
                } else if (obstacleState[r][c] == 2) {
                    g2.setColor(new Color(225,29,72)); g2.setStroke(new BasicStroke(2.8f));
                    g2.drawRoundRect(x+1, y+1, width-3, height-3, 16, 16);
                } else {
                    g2.setColor(UIComponents.CARD_BORDER); g2.setStroke(new BasicStroke(1.2f));
                    g2.drawRoundRect(x, y, width-1, height-1, 16, 16);
                }
                g2.dispose();
            }
            @Override public Insets getBorderInsets(Component c) { return new Insets(3,3,3,3); }
            @Override public boolean isBorderOpaque()             { return false; }
        };
    }

    private ImageIcon resizedIcon(String path) {
        ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(path)));
        return new ImageIcon(icon.getImage().getScaledInstance(56, 56, Image.SCALE_SMOOTH));
    }

    private boolean playable(int r, int c) {
        return shape[r][c] == 1 && imagePaths[r][c] != null;
    }

    private boolean isAdjacent(int r1, int c1, int r2, int c2) {
        return shape[r1][c1]==1 && shape[r2][c2]==1 &&
                ((Math.abs(r1-r2)==1 && c1==c2) || (Math.abs(c1-c2)==1 && r1==r2));
    }

    private void swapTiles(int r1, int c1, int r2, int c2) {
        String tmpPath = imagePaths[r1][c1];
        imagePaths[r1][c1] = imagePaths[r2][c2];
        imagePaths[r2][c2] = tmpPath;

        int tmpState = obstacleState[r1][c1];
        obstacleState[r1][c1] = obstacleState[r2][c2];
        obstacleState[r2][c2] = tmpState;

        tiles[r1][c1].setIcon(resizedIcon(imagePaths[r1][c1]));
        tiles[r2][c2].setIcon(resizedIcon(imagePaths[r2][c2]));
        tiles[r1][c1].repaint();
        tiles[r2][c2].repaint();

        constraint.consume();
    }

    // Per-tile click handler - decides whether this click selects or swaps.
    private class TileClickListener extends MouseAdapter {
        private final int r, c;
        TileClickListener(int r, int c) { this.r = r; this.c = c; }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (animating) return;
            if (constraint.isExhausted()) return;
            if (obstacleState[r][c] > 0) return;

            if (selectedRow == -1) {
                selectedRow = r; selectedCol = c;
                tiles[r][c].setBorder(createTileBorder(r, c, true));
            } else {
                if (isAdjacent(selectedRow, selectedCol, r, c) && obstacleState[selectedRow][selectedCol] == 0) {
                    swapTiles(selectedRow, selectedCol, r, c);
                    javax.swing.Timer delay = new javax.swing.Timer(config.getSwapDelayMs(), e2 -> checkMatchesWithAnimation());
                    delay.setRepeats(false);
                    delay.start();
                }
                tiles[selectedRow][selectedCol].setBorder(createTileBorder(selectedRow, selectedCol, false));
                selectedRow = -1;
            }
        }
    }

    private void checkMatchesWithAnimation() {
        boolean[][] matched = new boolean[rows][cols];
        boolean matchFound = false;

        for (int r = 0; r <= rows-3; r++)
            for (int c = 0; c < cols; c++)
                if (playable(r,c) && playable(r+1,c) && playable(r+2,c)
                        && imagePaths[r][c].equals(imagePaths[r+1][c])
                        && imagePaths[r][c].equals(imagePaths[r+2][c])) {
                    matched[r][c] = matched[r+1][c] = matched[r+2][c] = true; matchFound = true;
                }

        for (int r = 0; r < rows; r++)
            for (int c = 0; c <= cols-3; c++)
                if (playable(r,c) && playable(r,c+1) && playable(r,c+2)
                        && imagePaths[r][c].equals(imagePaths[r][c+1])
                        && imagePaths[r][c].equals(imagePaths[r][c+2])) {
                    matched[r][c] = matched[r][c+1] = matched[r][c+2] = true; matchFound = true;
                }

        if (matchFound) {
            animating = true;
            javax.swing.Timer vanishTimer = new javax.swing.Timer(35, null);
            final int[] step = {0};

            // Fade matched tiles out over ~10 frames before we actually delete them.
            vanishTimer.addActionListener(e -> {
                step[0]++;
                float alpha = 1.0f - (step[0] * 0.10f);
                for (int r = 0; r < rows; r++)
                    for (int c = 0; c < cols; c++)
                        if (matched[r][c]) {
                            tileOpacity[r][c] = Math.max(0.0f, alpha);
                            if (tiles[r][c] != null) tiles[r][c].repaint();
                        }

                if (step[0] >= 10) {
                    vanishTimer.stop();
                    int cleared = 0;
                    for (int r = 0; r < rows; r++) {
                        for (int c = 0; c < cols; c++) {
                            if (matched[r][c]) {
                                cleared++;
                                objective.onTileCleared(imagePaths[r][c]);
                                imagePaths[r][c] = null;
                                tileOpacity[r][c] = 1.0f;
                                if (tiles[r][c] != null) { tiles[r][c].setIcon(null); tiles[r][c].repaint(); }
                                damageAdjacentObstacles(r, c);
                            }
                        }
                    }

                    dropTiles(); refillTiles();
                    setScore(score + cleared * points);
                    updateObjectivesHUD();

                    if (isGoalAchieved()) { animating = false; checkGameEndConditions(); return; }

                    animateFallingTiles(() -> {
                        javax.swing.Timer cascadeTimer = new javax.swing.Timer(400, e2 -> {
                            ((javax.swing.Timer)e2.getSource()).stop();
                            checkMatchesWithAnimation();
                        });
                        cascadeTimer.setRepeats(false);
                        cascadeTimer.start();
                    });
                }
            });
            vanishTimer.start();
        } else {
            animating = false;
            updateObjectivesHUD();
            if (isGoalAchieved() || constraint.isExhausted()) checkGameEndConditions();
        }
    }

    private void animateFallingTiles(Runnable onComplete) {
        boolean hasOffsets = false;
        for (int r = 0; r < rows && !hasOffsets; r++)
            for (int c = 0; c < cols && !hasOffsets; c++)
                if (dropYOffset[r][c] != 0) hasOffsets = true;
        if (!hasOffsets) { onComplete.run(); return; }

        javax.swing.Timer dropTimer = new javax.swing.Timer(18, null);
        dropTimer.addActionListener(e -> {
            boolean active = false;
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++)
                    if (dropYOffset[r][c] != 0) {
                        // Move roughly a fifth of the remaining distance each frame.
                        int step = Math.max(5, Math.abs(dropYOffset[r][c]) / 5);
                        dropYOffset[r][c] += step;
                        if (dropYOffset[r][c] >= 0) dropYOffset[r][c] = 0;
                        else active = true;
                    }
            gridPanel.repaint();
            if (!active) { dropTimer.stop(); onComplete.run(); }
        });
        dropTimer.start();
    }

    private void damageAdjacentObstacles(int r, int c) {
        int[][] neighbors = {{r-1,c},{r+1,c},{r,c-1},{r,c+1}};
        for (int[] n : neighbors) {
            int nr = n[0], nc = n[1];
            if (nr>=0 && nr<rows && nc>=0 && nc<cols && shape[nr][nc]==1 && obstacleState[nr][nc]>0) {
                obstacleState[nr][nc]--;
                if (obstacleState[nr][nc]==0 && tiles[nr][nc]!=null) tiles[nr][nc].setToolTipText(null);
                if (tiles[nr][nc]!=null) tiles[nr][nc].repaint();
            }
        }
    }

    private void dropTiles() {
        for (int c = 0; c < cols; c++)
            for (int r = rows-1; r >= 0; r--) {
                if (shape[r][c]==0 || obstacleState[r][c]>0) continue;
                if (imagePaths[r][c] == null) {
                    // Walk upward until we find a tile we can pull down into this slot.
                    int k = r-1;
                    while (k>=0 && (shape[k][c]==0 || obstacleState[k][c]>0 || imagePaths[k][c]==null)) k--;
                    if (k >= 0) {
                        imagePaths[r][c] = imagePaths[k][c];
                        tiles[r][c].setIcon(tiles[k][c].getIcon());

                        // Negative offset makes the tile visually slide down into place.
                        dropYOffset[r][c] = -(r-k)*68;
                        imagePaths[k][c] = null;
                        tiles[k][c].setIcon(null);
                    }
                }
            }
    }

    private void refillTiles() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (shape[r][c]==1 && obstacleState[r][c]==0 && imagePaths[r][c]==null) {
                    String img = availableImages[random.nextInt(availableImages.length)];
                    imagePaths[r][c] = img;
                    tileOpacity[r][c] = 1.0f;
                    dropYOffset[r][c] = -68;
                    tiles[r][c].setIcon(resizedIcon(img));
                    tiles[r][c].repaint();
                }
    }

    private void setScore(int newScore) {
        this.score = newScore;
        if (scoreLabel != null) {
            int passScore = (objective instanceof ScoreObjective)
                    ? ((ScoreObjective) objective).getPassScore() : 0;
            scoreLabel.setText(passScore > 0
                    ? "Score: " + score + " / " + passScore
                    : "Score: " + score);
        }
    }

    private void checkGameEndConditions() {
        constraint.pause();
        if (isGoalAchieved()) {
            GameProgress.unlock(levelNumber + 1);
            int choice = UIComponents.showOptions(this, "Level Passed!", winMessage(), winOptions(), 1);
            if (choice == 0)      restartLevel();
            else if (choice == 1) { dispose(); openNextScreen(); }
            else                  System.exit(0);
        } else {
            int choice = UIComponents.showOptions(this, "Level Failed",
                    constraint.failureMessage() + "\n" + winMessage() + "\nTry again?",
                    new String[]{"Try Again", "Quit"}, 0);
            if (choice == 0) restartLevel();
            else             System.exit(0);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == restart) {
            restartLevel();
        } else if (e.getSource() == menu) {
            constraint.pause();
            int choice = UIComponents.showOptions(this, "Leave Level?",
                    "Return to the level menu?\nYour current progress will be lost.",
                    new String[]{"Stay", "Leave"}, 0);
            if (choice == 1) { dispose(); new LevelWindow(); }
            else             constraint.resume();
        } else if (e.getSource() == exit) {
            constraint.pause();
            int choice = UIComponents.showOptions(this, "Exit Game?",
                    "Are you sure you want to quit?",
                    new String[]{"Cancel", "Exit Game"}, 0);
            if (choice == 1) System.exit(0);
            else             constraint.resume();
        }
    }

    private void restartLevel() {
        score = 0;
        if (timeInfo  != null) {
            timeInfo.setForeground(UIComponents.TEXT_PRIMARY);
            timeInfo.setIcon(UIComponents.createTimerIcon(20, UIComponents.ACCENT_CYAN));
        }
        if (movesLabel != null) {
            movesLabel.setForeground(UIComponents.TEXT_PRIMARY);
            movesLabel.setIcon(UIComponents.createMoveIcon(18, UIComponents.ACCENT_CYAN));
        }
        objective.reset();
        constraint.reset();

        if (scoreLabel != null) {
            int passScore = (objective instanceof ScoreObjective)
                    ? ((ScoreObjective) objective).getPassScore() : 0;
            scoreLabel.setText(passScore > 0
                    ? "Score: " + score + " / " + passScore
                    : "Score: " + score);
        }

        gridPanel.removeAll();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                obstacleState[r][c] = 0;
        populateGridWithoutMatches();
        objective.prepareBoard(obstacleState, shape, rows, cols, random);
        applyObstacleTooltips();
        updateObjectivesHUD();
        startEntranceAnimation();
    }
}

// Immutable snapshot of the game state that objectives use to check progress.
class LevelState {
    private final int score;
    private final int[][] obstacleState;
    private final int[][] shape;
    private final int rows;
    private final int cols;

    public LevelState(int score, int[][] obstacleState, int[][] shape) {
        this.score = score;
        this.obstacleState = obstacleState;
        this.shape = shape;
        this.rows = shape.length;
        this.cols = shape[0].length;
    }

    public int getScore() {
        return score;
    }

    public int countIce() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (shape[r][c] == 1 && obstacleState[r][c] == 1) count++;
            }
        }
        return count;
    }

    public int countLocks() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (shape[r][c] == 1 && obstacleState[r][c] == 2) count++;
            }
        }
        return count;
    }

    public int countObstacles() {
        return countIce() + countLocks();
    }
}
