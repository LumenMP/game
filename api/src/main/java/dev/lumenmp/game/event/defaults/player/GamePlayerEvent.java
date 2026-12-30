package dev.lumenmp.game.event.defaults.player;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;

public abstract class GamePlayerEvent extends PlayerEvent {

    private final Match match;
    private final GamePlayer gamePlayer;

    protected GamePlayerEvent(final Match match, final GamePlayer gamePlayer, final Player player) {
        super(player);
        this.match = match;
        this.gamePlayer = gamePlayer;
    }

    public Match match() {
        return this.match;
    }

    public GamePlayer gamePlayer() {
        return this.gamePlayer;
    }
}
