package dev.lumenmp.game.team;

import dev.lumenmp.game.GameTranslationKeys;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

public record TeamStyle(NamedTextColor color, @Nullable String symbol) {

    private static final List<NamedTextColor> COLORS = List.of(
            NamedTextColor.RED,
            NamedTextColor.BLUE,
            NamedTextColor.GREEN,
            NamedTextColor.YELLOW,
            NamedTextColor.AQUA,
            NamedTextColor.LIGHT_PURPLE,
            NamedTextColor.GOLD,
            NamedTextColor.DARK_GREEN,
            NamedTextColor.DARK_AQUA,
            NamedTextColor.DARK_PURPLE,
            NamedTextColor.DARK_RED,
            NamedTextColor.DARK_BLUE,
            NamedTextColor.GRAY,
            NamedTextColor.WHITE);
    private static final List<String> SYMBOLS = List.of("♠", "♥", "♦", "♣", "★", "☀", "☾", "✿");

    public static final List<TeamStyle> POOL = buildPool();

    private static List<TeamStyle> buildPool() {
        final List<TeamStyle> pool = new ArrayList<>();
        COLORS.forEach(color -> pool.add(new TeamStyle(color, null)));
        for (final String symbol : SYMBOLS) {
            COLORS.forEach(color -> pool.add(new TeamStyle(color, symbol)));
        }
        return List.copyOf(pool);
    }

    public Component prefix() {
        return this.symbol == null ? empty() : text(this.symbol + " ", this.color);
    }

    public Component displayName() {
        final String colorKey = GameTranslationKeys.TEAM_KEY
                .append("color")
                .append(this.color.toString())
                .key();
        return text().append(this.prefix(), translatable(colorKey, this.color)).build();
    }
}
