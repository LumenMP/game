package dev.lumenmp.game;

import dev.lumenmp.game.host.HostServiceImpl;
import dev.lumenmp.game.listener.GameListener;
import dev.lumenmp.game.listener.MatchMessageListener;
import dev.lumenmp.game.team.TeamDisplayServiceImpl;
import dev.lumenmp.game.type.GameService;
import dev.lumenmp.game.type.GameServiceImpl;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public final class GameEnginePlugin extends JavaPlugin {

    private static final String HOST_VARIABLE = "LUMEN_GAME_HOST";

    private LumenEngine lumenEngine;
    private GameEngine gameEngine;

    @Override
    public void onLoad() {
        System.setProperty("dominion.show-banner", "false");
    }

    @Override
    public void onEnable() {
        this.lumenEngine = this.getServer().getServicesManager().load(LumenEngine.class);
        if (this.lumenEngine == null) {
            this.getLogger().warning("Failed to load Paper Engine, disabling Game Engine...");
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        final EventService eventService = this.lumenEngine.eventService(this);
        final GameService gameService = new GameServiceImpl(this, this.lumenEngine, eventService);
        this.gameEngine = new GameEngineImpl(
                eventService,
                this.lumenEngine.lampBuilder(this).build(),
                this.lumenEngine,
                gameService,
                new HostServiceImpl(this, eventService),
                new TeamDisplayServiceImpl(gameService));
        this.getServer().getServicesManager().register(GameEngine.class, this.gameEngine, this, ServicePriority.Normal);
        eventService.registerListeners(new GameListener(this.gameEngine), new MatchMessageListener());

        this.gameEngine.hostService().handle(this::initialHost);
    }

    private @Nullable UUID initialHost() {
        final String value = System.getenv(HOST_VARIABLE);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value.strip());
        } catch (final IllegalArgumentException exception) {
            this.getLogger().warning(HOST_VARIABLE + " is not a valid UUID, the match starts without a host");
            return null;
        }
    }

    public LumenEngine lumenEngine() {
        return this.lumenEngine;
    }

    public GameEngine gameEngine() {
        return this.gameEngine;
    }
}
