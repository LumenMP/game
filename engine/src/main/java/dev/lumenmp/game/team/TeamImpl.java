package dev.lumenmp.game.team;

import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class TeamImpl implements Team {

    private static final int INVENTORY_SIZE = 27;

    private final TeamStyle style;
    private final org.bukkit.scoreboard.Team nameTags;
    private final TeamService teamService;
    private final Inventory inventory;
    private final Set<UUID> members;

    TeamImpl(
            final Server server,
            final TeamStyle style,
            final org.bukkit.scoreboard.Team nameTags,
            final TeamService teamService) {
        this.style = style;
        this.nameTags = nameTags;
        this.teamService = teamService;
        this.inventory = server.createInventory(null, INVENTORY_SIZE);

        nameTags.color(style.color());
        nameTags.prefix(style.prefix());
        nameTags.setOption(
                org.bukkit.scoreboard.Team.Option.COLLISION_RULE,
                org.bukkit.scoreboard.Team.OptionStatus.FOR_OTHER_TEAMS);

        this.members = new LinkedHashSet<>();
    }

    @Override
    public TeamStyle style() {
        return this.style;
    }

    @Override
    public Collection<UUID> members() {
        return List.copyOf(this.members);
    }

    @Override
    public @Nullable Inventory inventory() {
        return this.teamService.settings().inventory() ? this.inventory : null;
    }

    @Override
    public boolean add(final UUID playerId) {
        return this.teamService.join(this, playerId);
    }

    @Override
    public boolean remove(final UUID playerId) {
        if (!this.members.contains(playerId)) {
            return false;
        }

        this.teamService.leave(playerId);
        return true;
    }

    void addMember(final OfflinePlayer player) {
        this.members.add(player.getUniqueId());
        this.nameTags.addPlayer(player);
    }

    void removeMember(final OfflinePlayer player) {
        this.members.remove(player.getUniqueId());
        this.nameTags.removePlayer(player);
        if (this.members.isEmpty()) {
            this.nameTags.unregister();
        }
    }
}
