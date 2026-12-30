package dev.lumenmp.game.team;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TeamDisplayTask implements Runnable {

    private final Match match;
    private final Map<GamePlayer, TeamDisplay> activeDisplays = new HashMap<>();

    public TeamDisplayTask(final Match match) {
        this.match = match;
    }

    @Override
    public void run() {
        for (final GamePlayer gamePlayer : this.match.players()) {
            this.refresh(gamePlayer);
        }
    }

    public void hideAll() {
        List.copyOf(this.activeDisplays.keySet()).forEach(this::hide);
    }

    private void refresh(final GamePlayer viewer) {
        final TeamService teamService = this.match.teamService();
        final Team team = teamService.teamOf(viewer.id());
        final Collection<GamePlayer> teammates = team == null || !this.isVisible(viewer)
                ? List.of()
                : teamService.aliveTeammates(viewer.id()).stream()
                        .filter(this::isVisible)
                        .toList();
        if (teammates.isEmpty()) {
            this.hide(viewer);
            return;
        }

        final TeamDisplay display = teamService.settings().display();
        if (this.activeDisplays.get(viewer) != display) {
            this.hide(viewer);
            this.activeDisplays.put(viewer, display);
        }
        display.show(viewer, team, teammates);
    }

    private void hide(final GamePlayer viewer) {
        final TeamDisplay display = this.activeDisplays.remove(viewer);
        if (display != null) {
            display.hide(viewer);
        }
    }

    private boolean isVisible(final GamePlayer gamePlayer) {
        return gamePlayer.state() == PlayerState.ALIVE && gamePlayer.player() != null;
    }
}
