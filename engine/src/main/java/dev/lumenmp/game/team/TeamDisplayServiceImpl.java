package dev.lumenmp.game.team;

import dev.lumenmp.common.repository.Repository;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.type.GameService;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;

public final class TeamDisplayServiceImpl implements TeamDisplayService {

    private final Repository<String, TeamDisplay> repository = new Repository<>(new LinkedHashMap<>());
    private final GameService gameService;

    public TeamDisplayServiceImpl(final GameService gameService) {
        this.gameService = gameService;
        this.repository.insert(TeamDisplay.NONE);
        this.repository.insert(new ActionBarTeamDisplay());
    }

    @Override
    public Collection<TeamDisplay> displays() {
        return this.repository.values();
    }

    @Override
    public @Nullable TeamDisplay findDisplay(final String identifier) {
        return this.repository.find(identifier);
    }

    @Override
    public void registerDisplay(final TeamDisplay display) {
        if (this.isReserved(display.id())) {
            throw new IllegalArgumentException("Team display id '" + display.id() + "' is reserved");
        }

        final TeamDisplay previousDisplay = this.repository.find(display.id());
        this.repository.insert(display);
        if (previousDisplay != null) {
            this.replaceSelected(previousDisplay, display);
        }
    }

    @Override
    public boolean unregisterDisplay(final String identifier) {
        final TeamDisplay display = this.repository.find(identifier);
        if (display == null || this.isReserved(identifier)) {
            return false;
        }

        this.repository.remove(identifier);
        this.replaceSelected(display, TeamDisplay.NONE);
        return true;
    }

    @Override
    public TeamDisplay nextDisplay(final TeamDisplay display) {
        final List<TeamDisplay> displays = List.copyOf(this.repository.values());
        return displays.get((displays.indexOf(display) + 1) % displays.size());
    }

    private boolean isReserved(final String identifier) {
        return TeamDisplay.NONE.id().equals(identifier);
    }

    private void replaceSelected(final TeamDisplay previousDisplay, final TeamDisplay display) {
        final Match match = this.gameService.match();
        if (match == null) {
            return;
        }

        final TeamService teamService = match.teamService();
        final TeamSettings settings = teamService.settings();
        if (settings.display() == previousDisplay) {
            teamService.settings(settings.withDisplay(display));
        }
    }
}
