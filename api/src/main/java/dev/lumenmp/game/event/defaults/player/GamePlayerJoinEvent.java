package dev.lumenmp.game.event.defaults.player;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public final class GamePlayerJoinEvent extends GamePlayerEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final boolean reconnection;

    public GamePlayerJoinEvent(
            final Match match, final GamePlayer gamePlayer, final Player player, final boolean reconnection) {
        super(match, gamePlayer, player);
        this.reconnection = reconnection;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public boolean reconnection() {
        return this.reconnection;
    }
}
