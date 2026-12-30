package dev.lumenmp.game.phase;

import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.Collection;

public abstract class Phase implements Identifiable<String> {

    protected final String id;

    protected Phase(final String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return this.id;
    }

    public JoinResult joinResult() {
        return JoinResult.ALLOWED;
    }

    public @Nullable PhaseSidebar sidebar() {
        return null;
    }

    public @Nullable Collection<GamePlayer> winners(final Match match) {
        return null;
    }

    public @Nullable Duration reconnectionDelay(final GamePlayer gamePlayer) {
        return null;
    }

    public void onStart(final Match match) {}

    public void onEnd(final Match match) {}
}
