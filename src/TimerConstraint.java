import javax.swing.Timer;
import java.util.function.Consumer;

/*
 Manages the countdown timer for a level.
 The timer decreases once every second.
 The allowed time is recalculated when the level is reset so changes in difficulty are applied.
 The level screen sets the timer callbacks before starting it.
 This allows the screen to update the timer display and
 handle the game when the time runs out.
 */
public final class TimerConstraint implements Constraint {
    private final int baseValue;
    private int timeSeconds;
    private Timer swingTimer;

    private Consumer<Integer> onTick;

    private Runnable onExpired;

    public TimerConstraint(int baseValue) {
        this.baseValue = baseValue;
        this.timeSeconds = computeTime();
    }

    public void setOnTick(Consumer<Integer> onTick)   { this.onTick = onTick; }

    public void setOnExpired(Runnable onExpired)       { this.onExpired = onExpired; }

    public int getTimeSeconds() { return timeSeconds; }

    @Override
    public void start() {
        if (swingTimer == null) {
            swingTimer = new Timer(1000, e -> tick());
        }
        swingTimer.start();
    }

    @Override public void consume() { }

    @Override public boolean isExhausted() { return timeSeconds <= 0; }

    @Override public String hudText()        { return timeSeconds + "s"; }

    @Override public String summaryLine()    { return "Time Remaining: " + timeSeconds + "s"; }

    @Override public String failureMessage() { return "Time's up!"; }

    @Override
    public void pause() {
        if (swingTimer != null) swingTimer.stop();
    }

    @Override
    public void resume() {
        if (swingTimer != null) swingTimer.start();
    }

    @Override
    public void reset() {
        if (swingTimer != null) swingTimer.stop();
        this.timeSeconds = computeTime();
        if (onTick != null) onTick.accept(timeSeconds);
        if (swingTimer != null) swingTimer.restart();
    }

    private void tick() {
        if (timeSeconds > 0) {
            timeSeconds--;
            if (onTick != null) onTick.accept(timeSeconds);
        } else {
            swingTimer.stop();
            if (onExpired != null) onExpired.run();
        }
    }

    private int computeTime() {
        GameProgress.Difficulty diff = GameProgress.getDifficulty();
        return Math.max(10, (int) Math.round(baseValue * diff.getTimeMultiplier()));
    }
}
