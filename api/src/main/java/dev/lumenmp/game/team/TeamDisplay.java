package dev.lumenmp.game.team;

import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.game.player.GamePlayer;

import java.util.Collection;

public interface TeamDisplay extends Identifiable<String> {

    TeamDisplay NONE = new TeamDisplay() {
        @Override
        public String id() {
            return "none";
        }

        @Override
        public void show(final GamePlayer viewer, final Team team, final Collection<GamePlayer> teammates) {}

        @Override
        public void hide(final GamePlayer viewer) {}
    };

    void show(final GamePlayer viewer, final Team team, final Collection<GamePlayer> teammates);

    void hide(final GamePlayer viewer);
}
