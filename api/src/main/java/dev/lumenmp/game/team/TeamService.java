package dev.lumenmp.game.team;

import dev.lumenmp.game.player.GamePlayer;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface TeamService {

    TeamSettings settings();

    void settings(final TeamSettings settings);

    default boolean enabled() {
        return !this.settings().ffa();
    }

    Collection<Team> teams();

    @Nullable Team teamOf(final UUID playerId);

    default boolean areTeammates(final UUID first, final UUID second) {
        final Team team = this.teamOf(first);
        return !first.equals(second) && team != null && team.equals(this.teamOf(second));
    }

    List<List<GamePlayer>> group(final Collection<GamePlayer> gamePlayers);

    Collection<GamePlayer> aliveTeammates(final UUID playerId);

    @Nullable Collection<GamePlayer> lastTeamStanding();

    @Nullable Team create(final UUID playerId);

    boolean invite(final UUID inviterId, final UUID inviteeId);

    @Nullable Team invitation(final UUID inviterId, final UUID inviteeId);

    boolean join(final Team team, final UUID playerId);

    void leave(final UUID playerId);

    void disband(final Team team);

    void clear();

    void assign(final Collection<UUID> playerIds);
}
