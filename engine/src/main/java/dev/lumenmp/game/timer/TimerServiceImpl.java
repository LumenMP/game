package dev.lumenmp.game.timer;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TimerServiceImpl implements TimerService {

    private static final long TICKS_PER_SECOND = 20;

    private final Match match;
    private final Plugin plugin;
    private final EventService eventService;

    private final Map<String, RunningTimer> runningTimers = new LinkedHashMap<>();

    public TimerServiceImpl(final Match match, final Plugin plugin, final EventService eventService) {
        this.match = match;
        this.plugin = plugin;
        this.eventService = eventService;
    }

    @Override
    public Collection<MatchTimer> timers() {
        return this.runningTimers.values().stream().map(RunningTimer::timer).toList();
    }

    @Override
    public @Nullable MatchTimer timer(final String id) {
        final RunningTimer runningTimer = this.runningTimers.get(id);
        return runningTimer == null ? null : runningTimer.timer();
    }

    @Override
    public void start(final MatchTimer timer) {
        if (this.runningTimers.containsKey(timer.id())) {
            throw new IllegalStateException("The timer '" + timer.id() + "' is already running");
        }

        final BukkitTask task = this.plugin
                .getServer()
                .getScheduler()
                .runTaskTimer(this.plugin, () -> this.tick(timer), TICKS_PER_SECOND, TICKS_PER_SECOND);
        this.runningTimers.put(timer.id(), new RunningTimer(timer, task));
        if (timer instanceof final Listener listener) {
            this.eventService.registerListener(listener);
        }

        timer.onStart(this.match);
    }

    @Override
    public boolean end(final String id) {
        final MatchTimer timer = this.timer(id);
        if (timer == null) {
            return false;
        }

        this.cancel(id);
        timer.onEnd(this.match);
        return true;
    }

    @Override
    public boolean cancel(final String id) {
        final RunningTimer runningTimer = this.runningTimers.remove(id);
        if (runningTimer == null) {
            return false;
        }

        runningTimer.task().cancel();
        if (runningTimer.timer() instanceof final Listener listener) {
            HandlerList.unregisterAll(listener);
        }
        return true;
    }

    @Override
    public void cancelAll() {
        List.copyOf(this.runningTimers.keySet()).forEach(this::cancel);
    }

    private void tick(final MatchTimer timer) {
        timer.timeLeft(timer.timeLeft() - 1);
        timer.onSecond(this.match);

        if (timer.timeLeft() == 0 && this.timer(timer.id()) == timer) {
            this.end(timer.id());
        }
    }

    private record RunningTimer(MatchTimer timer, BukkitTask task) {}
}
