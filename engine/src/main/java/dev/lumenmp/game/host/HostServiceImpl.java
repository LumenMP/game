package dev.lumenmp.game.host;

import com.google.common.collect.Lists;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class HostServiceImpl implements HostService {

    private final Collection<TickableHostResolver> tickableHostResolvers;

    private BukkitTask resolverTask;
    private UUID host;

    public HostServiceImpl(final Plugin plugin) {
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
            this.host = resolvedHost;

            if (this.resolverTask != null) {
                this.resolverTask.cancel();
                this.resolverTask = null;
            }
        }
    }

    @Override
    public UUID host() {
        return this.host;
    }
}
