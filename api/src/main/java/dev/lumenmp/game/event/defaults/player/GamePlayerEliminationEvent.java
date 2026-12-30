package dev.lumenmp.game.event.defaults.player;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public final class GamePlayerEliminationEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Match match;
    private final GamePlayer gamePlayer;

    public GamePlayerEliminationEvent(final Match match, final GamePlayer gamePlayer) {
        this.match = match;
        this.gamePlayer = gamePlayer;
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

    public GamePlayer gamePlayer() {
        return this.gamePlayer;
    }
}
