package dev.lumenmp.game.team;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import org.bukkit.Server;
import org.bukkit.scoreboard.Scoreboard;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public final class TeamServiceImpl implements TeamService {

    private static final String NAME_TAGS_PREFIX = "game_team_";

    private final Match match;
    private final Server server;

    private final Map<UUID, TeamImpl> memberships;
    private final Map<UUID, Map<UUID, Team>> invitations;

    private TeamSettings settings;
    private int createdTeams;

    public TeamServiceImpl(final Match match, final Server server, final TeamSettings settings) {
        this.match = match;
        this.server = server;
        this.settings = settings;

        this.memberships = new LinkedHashMap<>();
        this.invitations = new HashMap<>();
    }

    @Override
    public TeamSettings settings() {
        return this.settings;
    }

    @Override
    public void settings(final TeamSettings settings) {
        final boolean becomesRandom = settings.random() && !this.settings.random();
        this.settings = settings;

        if (becomesRandom || settings.ffa()) {
            this.clear();
            return;
        }
        this.teams().stream()
                .filter(team -> team.members().size() > settings.size())
                .forEach(this::disband);
    }

    @Override
    public Collection<Team> teams() {
        return List.copyOf(new LinkedHashSet<>(this.memberships.values()));
    }

    @Override
    public @Nullable Team teamOf(final UUID playerId) {
        return this.memberships.get(playerId);
    }

    @Override
    public List<List<GamePlayer>> group(final Collection<GamePlayer> gamePlayers) {
        final Map<Object, List<GamePlayer>> groups = new LinkedHashMap<>();
        for (final GamePlayer gamePlayer : gamePlayers) {
            final Team team = this.teamOf(gamePlayer.id());
            groups.computeIfAbsent(team == null ? gamePlayer.id() : team, _ -> new ArrayList<>())
                    .add(gamePlayer);
        }
        return List.copyOf(groups.values());
    }

    @Override
    public Collection<GamePlayer> aliveTeammates(final UUID playerId) {
        return this.match.players(PlayerState.ALIVE).stream()
                .filter(gamePlayer -> this.areTeammates(playerId, gamePlayer.id()))
                .toList();
    }

    @Override
    public @Nullable Collection<GamePlayer> lastTeamStanding() {
        final Collection<GamePlayer> survivors = this.match.players(PlayerState.ALIVE);
        if (this.group(survivors).size() > 1) {
            return null;
        }

        return this.match.players().stream()
                .filter(gamePlayer -> survivors.stream()
                        .anyMatch(survivor ->
                                survivor.equals(gamePlayer) || this.areTeammates(survivor.id(), gamePlayer.id())))
                .toList();
    }

    @Override
    public @Nullable Team create(final UUID playerId) {
        if (!this.enabled() || this.memberships.containsKey(playerId)) {
            return null;
        }

        final Scoreboard scoreboard = this.server.getScoreboardManager().getMainScoreboard();
        final TeamImpl team = new TeamImpl(
                this.server,
                this.nextStyle(),
                scoreboard.registerNewTeam(NAME_TAGS_PREFIX + this.createdTeams++),
                this);
        this.addMember(team, playerId);
        return team;
    }

    @Override
    public boolean invite(final UUID inviterId, final UUID inviteeId) {
        final Team team = this.teamOf(inviterId);
        if (team == null || this.isFull(team) || this.memberships.containsKey(inviteeId)) {
            return false;
        }

        this.invitations.computeIfAbsent(inviteeId, _ -> new HashMap<>()).put(inviterId, team);
        return true;
    }

    @Override
    public @Nullable Team invitation(final UUID inviterId, final UUID inviteeId) {
        return this.invitations.getOrDefault(inviteeId, Map.of()).get(inviterId);
    }

    @Override
    public boolean join(final Team team, final UUID playerId) {
        if (!(team instanceof final TeamImpl joinedTeam)
                || !this.memberships.containsValue(joinedTeam)
                || this.isFull(team)
                || this.memberships.containsKey(playerId)) {
            return false;
        }

        this.addMember(joinedTeam, playerId);
        return true;
    }

    @Override
    public void leave(final UUID playerId) {
        final TeamImpl team = this.memberships.remove(playerId);
        if (team != null) {
            team.removeMember(this.server.getOfflinePlayer(playerId));
            this.invitations.values().forEach(invitations -> invitations.remove(playerId));
        }
    }

    @Override
    public void disband(final Team team) {
        team.members().forEach(this::leave);
    }

    @Override
    public void clear() {
        this.memberships.clear();
        this.invitations.clear();
        this.server.getScoreboardManager().getMainScoreboard().getTeams().stream()
                .filter(nameTags -> nameTags.getName().startsWith(NAME_TAGS_PREFIX))
                .forEach(org.bukkit.scoreboard.Team::unregister);
    }

    @Override
    public void assign(final Collection<UUID> playerIds) {
        List.copyOf(this.memberships.keySet()).stream()
                .filter(playerId -> !playerIds.contains(playerId))
                .forEach(this::leave);
        if (!this.enabled()) {
            return;
        }

        if (this.settings.random()) {
            this.clear();
        }
        final List<UUID> unassigned = new ArrayList<>(playerIds);
        unassigned.removeAll(this.memberships.keySet());
        Collections.shuffle(unassigned);
        for (final UUID playerId : unassigned) {
            this.teams().stream()
                    .filter(team -> !this.isFull(team))
                    .max(Comparator.comparingInt(team -> team.members().size()))
                    .ifPresentOrElse(team -> this.join(team, playerId), () -> this.create(playerId));
        }
    }

    private void addMember(final TeamImpl team, final UUID playerId) {
        this.memberships.put(playerId, team);
        this.invitations.remove(playerId);
        team.addMember(this.server.getOfflinePlayer(playerId));
    }

    private boolean isFull(final Team team) {
        return team.members().size() >= this.settings.size();
    }

    private TeamStyle nextStyle() {
        final Set<TeamStyle> usedStyles = this.teams().stream().map(Team::style).collect(Collectors.toSet());
        return TeamStyle.POOL.stream()
                .filter(style -> !usedStyles.contains(style))
                .findFirst()
                .orElseGet(() -> TeamStyle.POOL.get(this.createdTeams % TeamStyle.POOL.size()));
    }
}
