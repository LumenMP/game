package dev.lumenmp.game.team;

public record TeamSettings(int size, boolean random, boolean friendlyFire, boolean inventory, TeamDisplay display) {

    public static final TeamSettings FFA = new TeamSettings(1, false, false, false, TeamDisplay.NONE);

    public TeamSettings {
        if (size < 1) {
            throw new IllegalArgumentException("A team needs at least one member, got " + size);
        }
    }

    public boolean ffa() {
        return this.size == 1;
    }

    public TeamSettings withSize(final int size) {
        return new TeamSettings(size, this.random, this.friendlyFire, this.inventory, this.display);
    }

    public TeamSettings withRandom(final boolean random) {
        return new TeamSettings(this.size, random, this.friendlyFire, this.inventory, this.display);
    }

    public TeamSettings withFriendlyFire(final boolean friendlyFire) {
        return new TeamSettings(this.size, this.random, friendlyFire, this.inventory, this.display);
    }

    public TeamSettings withInventory(final boolean inventory) {
        return new TeamSettings(this.size, this.random, this.friendlyFire, inventory, this.display);
    }

    public TeamSettings withDisplay(final TeamDisplay display) {
        return new TeamSettings(this.size, this.random, this.friendlyFire, this.inventory, display);
    }
}
