package dev.lumenmp.game.event.defaults.host;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public final class HostUpdateEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final @Nullable UUID previousHost;
    private final UUID host;

    public HostUpdateEvent(final @Nullable UUID previousHost, final UUID host) {
        this.previousHost = previousHost;
        this.host = host;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public @Nullable UUID previousHost() {
        return this.previousHost;
    }

    public UUID host() {
        return this.host;
    }
}
