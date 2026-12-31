package dev.lumenmp.game;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.type.GameType;
import org.jspecify.annotations.Nullable;

public interface GameService {

    @Nullable
    GameType game();

    @Nullable
    Match match();

    Match game(final GameType gameType);
}
