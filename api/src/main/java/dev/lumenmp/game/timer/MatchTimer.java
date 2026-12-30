package dev.lumenmp.game.timer;

import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.game.match.Match;

import java.time.Duration;

public abstract class MatchTimer implements Identifiable<String> {

    protected final String id;

    private int timeLeft;

    protected MatchTimer(final String id, final Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("The duration of the timer '" + id + "' cannot be negative");
        }

        this.id = id;
        this.timeLeft = Math.toIntExact(duration.toSeconds());
    }

    @Override
    public final String id() {
        return this.id;
    }

    public final int timeLeft() {
        return this.timeLeft;
    }

    public final void timeLeft(final int timeLeft) {
        this.timeLeft = Math.max(0, timeLeft);
    }

    public void onStart(final Match match) {}

    public void onSecond(final Match match) {}

    public void onEnd(final Match match) {}
}
