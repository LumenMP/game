package dev.lumenmp.game;

import dev.lumenmp.game.host.HostService;
import dev.lumenmp.game.team.TeamDisplayService;
import dev.lumenmp.game.type.GameService;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.Bukkit;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public interface GameEngine {

    static GameEngine gameEngine() {
        final GameEngine engine = Bukkit.getServicesManager().load(GameEngine.class);
        if (engine == null) {
            throw new IllegalStateException("Game-Engine is not enabled");
        }

        return engine;
    }

    EventService eventService();

    Lamp<BukkitCommandActor> lamp();

    LumenEngine paperEngine();

    GameService gameService();

    HostService hostService();

    TeamDisplayService teamDisplayService();
}
