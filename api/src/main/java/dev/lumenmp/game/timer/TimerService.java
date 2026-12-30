package dev.lumenmp.game.timer;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

public interface TimerService {

    Collection<MatchTimer> timers();

    @Nullable
    MatchTimer timer(final String id);

    void start(final MatchTimer timer);

    boolean end(final String id);

    boolean cancel(final String id);

    void cancelAll();
}
