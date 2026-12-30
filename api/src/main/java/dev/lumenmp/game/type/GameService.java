package dev.lumenmp.game.type;

import dev.lumenmp.game.match.Match;
import org.jspecify.annotations.Nullable;

public interface GameService {

    @Nullable
    Game game();

    @Nullable
    Match match();

    Match game(final Game game);
}
