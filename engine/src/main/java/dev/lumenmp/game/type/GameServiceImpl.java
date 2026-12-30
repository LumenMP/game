package dev.lumenmp.game.type;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.match.MatchImpl;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.plugin.Plugin;

public final class GameServiceImpl implements GameService {

    private final Plugin plugin;
    private final LumenEngine paperEngine;
    private final EventService eventService;

    private Game game;
    private volatile MatchImpl match;

    public GameServiceImpl(final Plugin plugin, final LumenEngine paperEngine, final EventService eventService) {
        this.plugin = plugin;
        this.paperEngine = paperEngine;
        this.eventService = eventService;
    }

    @Override
    public Game game() {
        return this.game;
    }

    @Override
    public Match match() {
        return this.match;
    }

    @Override
    public Match game(final Game game) {
        final MatchImpl previousMatch = this.match;
        final MatchImpl match = new MatchImpl(game, this.plugin, this.paperEngine, this.eventService);
        if (previousMatch != null) {
            previousMatch.close();
        }

        this.game = game;
        this.match = match;
        match.start();
        this.plugin.getServer().getOnlinePlayers().forEach(match::join);
        return match;
    }
}
