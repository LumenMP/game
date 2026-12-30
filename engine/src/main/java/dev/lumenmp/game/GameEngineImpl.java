package dev.lumenmp.game;

import dev.lumenmp.game.host.HostService;
import dev.lumenmp.game.team.TeamDisplayService;
import dev.lumenmp.game.type.GameService;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public record GameEngineImpl(
        EventService eventService,
        Lamp<BukkitCommandActor> lamp,
        LumenEngine paperEngine,
        GameService gameService,
        HostService hostService,
        TeamDisplayService teamDisplayService)
        implements GameEngine {}
