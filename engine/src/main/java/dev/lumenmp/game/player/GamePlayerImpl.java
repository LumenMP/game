package dev.lumenmp.game.player;

import dev.dominion.ecs.api.Dominion;
import dev.dominion.ecs.api.Entity;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public final class GamePlayerImpl implements GamePlayer {

    private final UUID id;
    private final Dominion dominion;
    private final Entity entity;

    private volatile PlayerState state = PlayerState.ELIMINATED;

    public GamePlayerImpl(final UUID id, final Dominion dominion) {
        this.id = id;
        this.dominion = dominion;
        this.entity = dominion.createEntity(new PlayerRef(this)).setState(this.state);
    }

    @Override
    public UUID id() {
        return this.id;
    }

    @Override
    public @Nullable Player player() {
        return Bukkit.getPlayer(this.id);
    }

    @Override
    public @Nullable <C> C component(final Class<C> type) {
        return this.entity.get(type);
    }

    @Override
    public void addComponent(final Object component) {
        this.removeComponent(component.getClass());
        this.entity.add(component);
    }

    @Override
    public boolean removeComponent(final Class<?> type) {
        this.requireOpen();
        if (type == PlayerRef.class) {
            throw new IllegalArgumentException("The player reference cannot be changed");
        }
        return this.entity.has(type) && this.entity.removeType(type);
    }

    @Override
    public PlayerState state() {
        return this.state;
    }

    @Override
    public void state(final PlayerState state) {
        this.state = state;
        this.entity.setState(state);
    }

    @Override
    public void reset() {
        this.removeComponent(LastAttack.class);

        final Player player = this.player();
        if (player != null) {
            player.closeInventory();
            player.getInventory().clear();
            player.clearActivePotionEffects();
            player.setAbsorptionAmount(0);
            player.setHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
            player.setFoodLevel(20);
            player.setSaturation(5);
            player.setExhaustion(0);
            player.setLevel(0);
            player.setExp(0);
            player.setArrowsInBody(0);
            player.setFreezeTicks(0);
            player.setFireTicks(0);
            player.setFallDistance(0);
        }
    }

    public void delete() {
        this.dominion.deleteEntity(this.entity);
    }

    private void requireOpen() {
        if (this.dominion.isClosed()) {
            throw new IllegalStateException("Match is closed");
        }
    }
}
