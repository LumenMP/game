package dev.lumenmp.game.sidebar;

import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;

import java.util.List;

public interface PhaseSidebar {

    Component title(final LumenPlayer viewer, final GamePlayer gamePlayer);

    List<Component> lines(final LumenPlayer viewer, final GamePlayer gamePlayer);
}
