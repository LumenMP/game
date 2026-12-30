package dev.lumenmp.game.team;

import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface Team {

    TeamStyle style();

    Collection<UUID> members();

    boolean add(final UUID playerId);

    boolean remove(final UUID playerId);

    @Nullable Inventory inventory();
}
