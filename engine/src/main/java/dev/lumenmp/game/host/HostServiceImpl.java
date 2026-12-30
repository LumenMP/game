package dev.lumenmp.game.host;

import com.google.common.collect.Lists;
import dev.lumenmp.game.event.defaults.host.HostUpdateEvent;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class HostServiceImpl implements HostService {

    private final EventService eventService;
    private final Collection<TickableHostResolver> tickableHostResolvers;

    private @Nullable BukkitTask resolverTask;
    private volatile @Nullable UUID host;

    public HostServiceImpl(final Plugin plugin, final EventService eventService) {
        this.eventService = eventService;
        this.tickableHostResolvers = Lists.newArrayList();
        this.resolverTask = plugin.getServer().getScheduler().runTaskTimer(plugin, new HostResolverTask(this), 0, 1);
    }

    @Override
    public Collection<TickableHostResolver> tickableHostResolvers() {
        return List.copyOf(this.tickableHostResolvers);
    }

    @Override
    public void addTickableHostResolver(final TickableHostResolver resolver) {
        this.tickableHostResolvers.add(resolver);
    }

    @Override
    public void handle(final HostResolver resolver) {
        final UUID resolvedHost = resolver.resolveHost();
        if (resolvedHost != null) {
            final UUID previousHost = this.host;
            this.host = resolvedHost;

            if (this.resolverTask != null) {
                this.resolverTask.cancel();
                this.resolverTask = null;
            }
            if (!resolvedHost.equals(previousHost)) {
                this.eventService.dispatchEvent(new HostUpdateEvent(previousHost, resolvedHost));
            }
        }
    }

    @Override
    public @Nullable UUID host() {
        return this.host;
    }

    @Override
    public boolean isHost(final UUID id) {
        return id.equals(this.host);
    }

    @Override
    public boolean hasHostAccess(final UUID id) {
        return this.isHost(id) || Bukkit.getOfflinePlayer(id).isOp();
    }
}
