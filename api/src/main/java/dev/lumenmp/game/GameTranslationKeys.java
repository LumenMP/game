package dev.lumenmp.game;

import dev.kurai.i18n4j.TranslationKey;

import static dev.kurai.i18n4j.TranslationKey.translationKey;

public final class GameTranslationKeys {

    public static final TranslationKey BASE_KEY = translationKey("game");
    public static final TranslationKey COMMAND_KEY = BASE_KEY.append("command");
    public static final TranslationKey TEAM_KEY = BASE_KEY.append("team");

    private GameTranslationKeys() {}
}
