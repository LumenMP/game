package dev.lumenmp.game.type;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.common.name.Nameable;
import dev.lumenmp.game.world.WorldProvider;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.team.TeamSettings;

import java.util.Collection;

public interface GameType extends Identifiable<String>, Nameable<TranslationKey> {

    Collection<String> developers();

    WorldProvider worldProvider();

    Phase initialPhase();

    default TeamSettings teamSettings() {
        return TeamSettings.FFA;
    }
}
