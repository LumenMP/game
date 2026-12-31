package dev.lumenmp.game.match;

import dev.dominion.ecs.api.Dominion;
import dev.dominion.ecs.engine.EntityRepository;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.event.defaults.match.MatchVictoryEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerEliminationEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerJoinEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerQuitEvent;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.player.*;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import dev.lumenmp.game.team.TeamDisplayTask;
import dev.lumenmp.game.team.TeamService;
import dev.lumenmp.game.team.TeamServiceImpl;
import dev.lumenmp.game.timer.TimerService;
import dev.lumenmp.game.timer.TimerServiceImpl;
import dev.lumenmp.game.type.GameType;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.paper.event.EventService;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.paper.sidebar.SidebarService;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class MatchImpl implements Match {

    private static final int TICKS_PER_SECOND = 20;
    private static final int MILLIS_PER_TICK = 1000 / TICKS_PER_SECOND;
    private static final int TEAM_DISPLAY_PERIOD_TICKS = 5;
    private static final int LAST_ATTACK_LIFETIME_TICKS = 15 * TICKS_PER_SECOND;

    private final GameType gameType;
    private final Plugin plugin;
    private final LumenEngine paperEngine;
    private final EventService eventService;
    private final World world;
    private final Dominion dominion;
    private final TimerService timerService;
    private final TeamService teamService;
    private final TeamDisplayTask teamDisplayTask;

    private final Map<UUID, GamePlayerImpl> players;
    private final Map<UUID, BukkitTask> disconnectionTasks;

    private volatile Phase phase;
    private BukkitTask teamDisplayUpdater;
    private CompletableFuture<Void> lastBroadcast = CompletableFuture.completedFuture(null);

    public MatchImpl(
            final GameType gameType, final Plugin plugin, final LumenEngine paperEngine, final EventService eventService) {
        this.gameType = gameType;
        this.plugin = plugin;
        this.paperEngine = paperEngine;
        this.eventService = eventService;
        this.world = gameType.worldProvider().world();
        this.dominion = new EntityRepository.Factory().create(gameType.id());
        this.timerService = new TimerServiceImpl(this, plugin, eventService);
        this.teamService = new TeamServiceImpl(this, plugin.getServer(), gameType.teamSettings());
        this.teamDisplayTask = new TeamDisplayTask(this);
        this.players = new ConcurrentHashMap<>();
        this.disconnectionTasks = new HashMap<>();
        this.phase = gameType.initialPhase();
    }

    public void start() {
        this.teamService.clear();
        this.teamDisplayUpdater = this.plugin
                .getServer()
                .getScheduler()
                .runTaskTimer(this.plugin, this.teamDisplayTask, 0, TEAM_DISPLAY_PERIOD_TICKS);
        this.startPhase(this.phase);
    }

    public void close() {
        this.endPhase(this.phase);
        this.refreshSidebars(null);
        this.disconnectionTasks.values().forEach(BukkitTask::cancel);
        this.disconnectionTasks.clear();
        this.teamDisplayUpdater.cancel();
        this.teamDisplayTask.hideAll();
        this.teamService.clear();
        this.players.clear();
        this.dominion.close();
    }

    @Override
    public GameType game() {
        return this.gameType;
    }

    @Override
    public World world() {
        return this.world;
    }

    @Override
    public Dominion dominion() {
        return this.dominion;
    }

    @Override
    public TimerService timerService() {
        return this.timerService;
    }

    @Override
    public TeamService teamService() {
        return this.teamService;
    }

    @Override
    public Phase phase() {
        return this.phase;
    }

    @Override
    public void phase(final Phase phase) {
        this.endPhase(this.phase);
        this.phase = phase;
        this.startPhase(phase);
    }

    @Override
    public Collection<GamePlayer> players() {
        return Collections.unmodifiableCollection(this.players.values());
    }

    @Override
    public Collection<GamePlayer> players(final PlayerState state) {
        return this.dominion.findEntitiesWith(PlayerRef.class).withState(state).stream()
                .map(result -> result.comp().gamePlayer())
                .toList();
    }

    @Override
    public Collection<GamePlayer> playersWith(final Class<?>... componentTypes) {
        return this.dominion.findEntitiesWith(PlayerRef.class).withAlso(componentTypes).stream()
                .map(result -> result.comp().gamePlayer())
                .toList();
    }

    @Override
    public @Nullable GamePlayer player(final UUID id) {
        return this.players.get(id);
    }

    @Override
    public @Nullable GamePlayer lastAttacker(final GamePlayer victim) {
        final LastAttack lastAttack = victim.component(LastAttack.class);
        if (lastAttack == null
                || this.plugin.getServer().getCurrentTick() - lastAttack.tick() > LAST_ATTACK_LIFETIME_TICKS) {
            return null;
        }

        return this.player(lastAttack.attackerId());
    }

    @Override
    public void spawn(final GamePlayer gamePlayer, final Location location) {
        final Player player = gamePlayer.player();
        if (player == null) {
            return;
        }

        gamePlayer.reset();
        player.teleport(location);
        gamePlayer.state(PlayerState.ALIVE);
    }

    @Override
    public void eliminate(final GamePlayer gamePlayer) {
        if (gamePlayer.state() == PlayerState.ELIMINATED) {
            return;
        }

        gamePlayer.state(PlayerState.ELIMINATED);
        final Player player = gamePlayer.player();
        if (player != null) {
            this.spectate(gamePlayer, player);
        }
        this.eventService.dispatchEvent(new GamePlayerEliminationEvent(this, gamePlayer));
        this.checkVictory();
    }

    @Override
    public void revive(final GamePlayer gamePlayer, final Location location) {
        final Player player = gamePlayer.player();
        if (player == null || gamePlayer.state() != PlayerState.ELIMINATED) {
            return;
        }

        if (player.getGameMode() == GameMode.SPECTATOR) {
            final GameMode previousGameMode = player.getPreviousGameMode();
            player.setGameMode(
                    previousGameMode == null ? this.plugin.getServer().getDefaultGameMode() : previousGameMode);
        }
        this.spawn(gamePlayer, location);
    }

    @Override
    public void checkVictory() {
        final Collection<GamePlayer> winners = this.phase.winners(this);
        if (winners != null) {
            this.eventService.dispatchEvent(new MatchVictoryEvent(this, winners));
        }
    }

    @Override
    public void broadcast(final TranslationKey key, final ComponentLike... args) {
        final List<LumenPlayer> receivers = this.plugin.getServer().getOnlinePlayers().stream()
                .map(this.paperEngine::player)
                .toList();
        this.lastBroadcast = this.lastBroadcast
                .thenRunAsync(
                        () -> receivers.forEach(receiver -> receiver.sendMessage(key, args)),
                        task -> this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, task))
                .exceptionally(failure -> {
                    this.plugin.getLogger().log(Level.SEVERE, "Failed to broadcast " + key.key(), failure);
                    return null;
                });
    }

    @Override
    public boolean allowed(final UUID uniqueId) {
        final GamePlayer gamePlayer = this.players.get(uniqueId);
        return (gamePlayer != null && gamePlayer.state() != PlayerState.ELIMINATED)
                || this.phase.joinResult() != JoinResult.DENIED;
    }

    @Override
    public void join(final Player player) {
        final UUID uniqueId = player.getUniqueId();
        final GamePlayerImpl knownPlayer = this.players.get(uniqueId);
        final boolean reconnection = knownPlayer != null;
        final GamePlayerImpl gamePlayer = reconnection ? knownPlayer : this.register(uniqueId);

        final BukkitTask disconnectionTask = this.disconnectionTasks.remove(uniqueId);
        if (disconnectionTask != null) {
            disconnectionTask.cancel();
        }

        if (gamePlayer.state() == PlayerState.ELIMINATED) {
            this.spectate(gamePlayer, player);
        }

        this.eventService.dispatchEvent(new GamePlayerJoinEvent(this, gamePlayer, player, reconnection));

        final PhaseSidebar sidebar = this.phase.sidebar();
        if (sidebar != null) {
            this.showSidebar(sidebar, gamePlayer, player);
        }
    }

    @Override
    public void quit(final Player player) {
        final GamePlayerImpl gamePlayer = this.players.get(player.getUniqueId());
        if (gamePlayer == null) {
            return;
        }

        this.eventService.dispatchEvent(new GamePlayerQuitEvent(this, gamePlayer, player));

        if (gamePlayer.state() == PlayerState.PENDING) {
            this.unregister(gamePlayer);
        } else if (gamePlayer.state() != PlayerState.ELIMINATED) {
            this.scheduleElimination(gamePlayer);
        }
    }

    private void scheduleElimination(final GamePlayer gamePlayer) {
        final Duration delay = this.phase.reconnectionDelay(gamePlayer);
        if (delay == null) {
            return;
        }

        final BukkitTask task = this.plugin
                .getServer()
                .getScheduler()
                .runTaskLater(
                        this.plugin,
                        () -> {
                            this.disconnectionTasks.remove(gamePlayer.id());
                            this.eliminate(gamePlayer);
                        },
                        delay.toMillis() / MILLIS_PER_TICK);
        this.disconnectionTasks.put(gamePlayer.id(), task);
    }

    private void spectate(final GamePlayer gamePlayer, final Player player) {
        gamePlayer.reset();
        player.setGameMode(GameMode.SPECTATOR);
    }

    private void startPhase(final Phase phase) {
        if (phase instanceof final Listener listener) {
            this.eventService.registerListener(listener);
        }

        phase.onStart(this);
        if (this.phase == phase) {
            this.refreshSidebars(phase.sidebar());
        }
    }

    private void endPhase(final Phase phase) {
        if (phase instanceof final Listener listener) {
            HandlerList.unregisterAll(listener);
        }
        this.timerService.cancelAll();

        phase.onEnd(this);
    }

    private void refreshSidebars(final @Nullable PhaseSidebar sidebar) {
        for (final GamePlayer gamePlayer : this.players.values()) {
            final Player player = gamePlayer.player();
            if (player == null) {
                continue;
            }

            if (sidebar == null) {
                this.paperEngine.sidebarService().hide(player);
            } else {
                this.showSidebar(sidebar, gamePlayer, player);
            }
        }
    }

    private void showSidebar(final PhaseSidebar sidebar, final GamePlayer gamePlayer, final Player player) {
        final SidebarService sidebarService = this.paperEngine.sidebarService();
        sidebarService.title(player, viewer -> sidebar.title(viewer, gamePlayer));
        sidebarService.lines(player, viewer -> sidebar.lines(viewer, gamePlayer));
    }

    private GamePlayerImpl register(final UUID uniqueId) {
        final GamePlayerImpl gamePlayer = new GamePlayerImpl(uniqueId, this.dominion);
        if (this.phase.joinResult() == JoinResult.ALLOWED) {
            gamePlayer.state(PlayerState.PENDING);
        }

        this.players.put(uniqueId, gamePlayer);
        return gamePlayer;
    }

    private void unregister(final GamePlayerImpl gamePlayer) {
        this.players.remove(gamePlayer.id());
        gamePlayer.delete();
    }
}
