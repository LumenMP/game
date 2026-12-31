package dev.lumenmp.game.match;

import dev.dominion.ecs.api.Dominion;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.team.TeamService;
import dev.lumenmp.game.timer.TimerService;
import dev.lumenmp.game.type.GameType;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface Match {

    GameType game();

    World world();

    Dominion dominion();

    TimerService timerService();

    TeamService teamService();

    Phase phase();

    void phase(final Phase phase);

    Collection<GamePlayer> players();

    Collection<GamePlayer> players(final PlayerState state);

    Collection<GamePlayer> playersWith(final Class<?>... componentTypes);

    @Nullable
    GamePlayer player(final UUID id);

    @Nullable
    GamePlayer lastAttacker(final GamePlayer victim);

    void spawn(final GamePlayer player, final Location location);

    void eliminate(final GamePlayer player);

    void revive(final GamePlayer player, final Location location);

    void checkVictory();

    void broadcast(final TranslationKey key, final ComponentLike... args);

    boolean allowed(final UUID uniqueId);

    void join(final Player player);

    void quit(final Player player);
}
