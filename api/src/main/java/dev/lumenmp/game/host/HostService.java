package dev.lumenmp.game.host;

import java.util.Collection;
import java.util.UUID;

public interface HostService {

    Collection<TickableHostResolver> tickableHostResolvers();

    void addTickableHostResolver(final TickableHostResolver resolver);

    void handle(final HostResolver resolver);

    UUID host();
}
