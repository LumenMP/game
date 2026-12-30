package dev.lumenmp.game.host;

import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface HostService {

    Collection<TickableHostResolver> tickableHostResolvers();

    void addTickableHostResolver(final TickableHostResolver resolver);

    void handle(final HostResolver resolver);

    @Nullable
    UUID host();

    boolean isHost(final UUID id);

    boolean hasHostAccess(final UUID id);
}
