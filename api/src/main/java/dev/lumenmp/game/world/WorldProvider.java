package dev.lumenmp.game.world;

import org.bukkit.World;

@FunctionalInterface
public interface WorldProvider {

    World world();
}
