package dev.lumenmp.game.event.defaults.match;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Collection;
import java.util.List;

public final class MatchVictoryEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Match match;
    private final Collection<GamePlayer> winners;

    public MatchVictoryEvent(final Match match, final Collection<GamePlayer> winners) {
        this.match = match;
        this.winners = List.copyOf(winners);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public Match match() {
        return this.match;
    }

    public Collection<GamePlayer> winners() {
        return this.winners;
    }

    public boolean draw() {
        return this.winners.isEmpty();
    }
}
