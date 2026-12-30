package dev.lumenmp.game.listener;

import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.game.GameEngine;
import dev.lumenmp.game.GameTranslationKeys;
import dev.lumenmp.game.event.defaults.player.GamePlayerDeathEvent;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.LastAttack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.UUID;

public final class GameListener implements Listener {

    private final GameEngine gameEngine;

    public GameListener(final GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @EventHandler
    public void onPreLogin(final AsyncPlayerPreLoginEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match != null && !match.allowed(event.getUniqueId())) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    GlobalTranslator.render(
                            Component.translatable(GameTranslationKeys.BASE_KEY
                                    .append("join_denied")
                                    .key()),
                            this.locale(event.getUniqueId())));
        }
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match != null) {
            match.join(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match != null) {
            match.quit(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFriendlyFire(final EntityDamageEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match != null
                && !match.teamService().settings().friendlyFire()
                && event.getEntity() instanceof final Player victim
                && event.getDamageSource().getCausingEntity() instanceof final Player attacker
                && match.teamService().areTeammates(attacker.getUniqueId(), victim.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(final EntityDamageEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match == null
                || !(event.getEntity() instanceof final Player victim)
                || !(event.getDamageSource().getCausingEntity() instanceof final Player attacker)
                || attacker.equals(victim)) {
            return;
        }

        final GamePlayer gamePlayer = match.player(victim.getUniqueId());
        if (gamePlayer != null) {
            gamePlayer.addComponent(
                    new LastAttack(attacker.getUniqueId(), victim.getServer().getCurrentTick()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(final PlayerDeathEvent event) {
        final Match match = this.gameEngine.gameService().match();
        if (match == null) {
            return;
        }

        final Player victim = event.getPlayer();
        final GamePlayer gamePlayer = match.player(victim.getUniqueId());
        if (gamePlayer != null) {
            this.gameEngine
                    .eventService()
                    .dispatchEvent(
                            new GamePlayerDeathEvent(match, gamePlayer, this.killer(match, gamePlayer, victim), event));
        }
    }

    private @Nullable GamePlayer killer(final Match match, final GamePlayer gamePlayer, final Player victim) {
        final Player killer = victim.getKiller();
        return killer == null || killer.equals(victim)
                ? match.lastAttacker(gamePlayer)
                : match.player(killer.getUniqueId());
    }

    private Locale locale(final UUID id) {
        return this.gameEngine
                .paperEngine()
                .client()
                .profileService()
                .findProfileById(id)
                .map(Profile::locale)
                .orElse(Locale.ENGLISH);
    }
}
