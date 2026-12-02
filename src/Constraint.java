/*

 This interface manages the level limit.
 The limit can be time or number of moves.
 Each constraint handles its own data.
 TimerConstraint handles time limits.
 MovesConstraint handles move limits.
 Each class manages its own timer if needed.
 Callers do not need to check the constraint type.
 This keeps the constraint logic separate from the level.
*/
public interface Constraint {
    void start();

    void consume();

    boolean isExhausted();

    String hudText();

    String summaryLine();

    String failureMessage();

    void pause();

    void resume();

    void reset();
}
