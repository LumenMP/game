package dev.lumenmp.game.event.defaults.player;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public final class GamePlayerQuitEvent extends GamePlayerEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public GamePlayerQuitEvent(final Match match, final GamePlayer gamePlayer, final Player player) {
        super(match, gamePlayer, player);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
