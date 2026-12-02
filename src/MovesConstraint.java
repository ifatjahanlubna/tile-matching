import java.util.function.Consumer;

/*
 Keeps track of the remaining moves.
 Calculates the move limit based on the selected difficulty.
 The move count is updated whenever the player makes a move or resets the level.
 */
public final class MovesConstraint implements Constraint {
    private final int baseValue;
    private int movesLeft;

    private Consumer<Integer> onConsume;

    public MovesConstraint(int baseValue) {
        this.baseValue = baseValue;
        this.movesLeft = computeMoves();
    }

    public void setOnConsume(Consumer<Integer> onConsume) {
        this.onConsume = onConsume;
    }

    public int getMovesLeft() { return movesLeft; }

    @Override public void start() { }

    @Override
    public void consume() {
        if (movesLeft > 0) {
            movesLeft--;
            if (onConsume != null) onConsume.accept(movesLeft);
        }
    }

    @Override public boolean isExhausted() { return movesLeft <= 0; }

    @Override public String hudText()      { return "Moves: " + movesLeft; }

    @Override public String summaryLine()  { return "Moves Left: " + movesLeft; }

    @Override public String failureMessage() { return "Out of moves!"; }

    @Override public void pause()  { }
    @Override public void resume() { }

    @Override
    public void reset() {
        this.movesLeft = computeMoves();
        if (onConsume != null) onConsume.accept(movesLeft);
    }

    private int computeMoves() {
        GameProgress.Difficulty diff = GameProgress.getDifficulty();
        return Math.max(5, (int) Math.round(baseValue * diff.getMovesMultiplier()));
    }
}
