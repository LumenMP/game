package dev.lumenmp.game.event.defaults.player;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.jspecify.annotations.Nullable;

public final class GamePlayerDeathEvent extends GamePlayerEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final @Nullable GamePlayer killer;
    private final PlayerDeathEvent deathEvent;

    public GamePlayerDeathEvent(
            final Match match,
            final GamePlayer gamePlayer,
            final @Nullable GamePlayer killer,
            final PlayerDeathEvent deathEvent) {
        super(match, gamePlayer, deathEvent.getPlayer());
        this.killer = killer;
        this.deathEvent = deathEvent;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public @Nullable GamePlayer killer() {
        return this.killer;
    }

    public PlayerDeathEvent deathEvent() {
        return this.deathEvent;
    }

    @Override
    public boolean isCancelled() {
        return this.deathEvent.isCancelled();
    }

    @Override
    public void setCancelled(final boolean cancelled) {
        this.deathEvent.setCancelled(cancelled);
    }
}
