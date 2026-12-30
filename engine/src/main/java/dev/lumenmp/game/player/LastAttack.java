package dev.lumenmp.game.player;

import java.util.UUID;

public record LastAttack(UUID attackerId, int tick) {}
