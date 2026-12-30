package dev.lumenmp.game.listener;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.GameTranslationKeys;
import dev.lumenmp.game.event.defaults.player.GamePlayerJoinEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerQuitEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static net.kyori.adventure.text.Component.text;

public final class MatchMessageListener implements Listener {

    private static final TranslationKey JOIN_MESSAGE = GameTranslationKeys.BASE_KEY.append("join_message");
    private static final TranslationKey QUIT_MESSAGE = GameTranslationKeys.BASE_KEY.append("quit_message");

    @EventHandler
    public void onJoin(final GamePlayerJoinEvent event) {
        event.match().broadcast(JOIN_MESSAGE, text(event.getPlayer().getName()));
    }

    @EventHandler
    public void onQuit(final GamePlayerQuitEvent event) {
        event.match().broadcast(QUIT_MESSAGE, text(event.getPlayer().getName()));
    }
}
