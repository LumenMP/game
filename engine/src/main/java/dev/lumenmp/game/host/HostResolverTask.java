package dev.lumenmp.game.host;

final class HostResolverTask implements Runnable {

    private final HostService hostService;

    HostResolverTask(final HostService hostService) {
        this.hostService = hostService;
    }

    @Override
    public void run() {
        for (final TickableHostResolver resolver : this.hostService.tickableHostResolvers()) {
            this.hostService.handle(resolver);
            if (this.hostService.host() != null) {
                return;
            }
        }
    }
}
