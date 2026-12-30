package dev.lumenmp.game.team;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

public interface TeamDisplayService {

    Collection<TeamDisplay> displays();

    @Nullable TeamDisplay findDisplay(final String identifier);

    void registerDisplay(final TeamDisplay display);

    boolean unregisterDisplay(final String identifier);

    TeamDisplay nextDisplay(final TeamDisplay display);
}
