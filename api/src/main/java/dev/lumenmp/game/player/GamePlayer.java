package dev.lumenmp.game.player;

import dev.lumenmp.common.identifier.Identifiable;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public interface GamePlayer extends Identifiable<UUID> {

    @Nullable Player player();

    PlayerState state();

    void state(final PlayerState state);

    void reset();

    <C> @Nullable C component(final Class<C> type);

    void addComponent(final Object component);

    boolean removeComponent(final Class<?> type);
}
