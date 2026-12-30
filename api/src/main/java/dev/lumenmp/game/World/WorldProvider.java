package dev.lumenmp.game.World;

import org.bukkit.World;

@FunctionalInterface
public interface WorldProvider {

    World world();
}
