package com.grahambartley.heistcraft.vault.enemy;

public record EnemyCues(
    boolean dead,
    boolean hurt,
    boolean windingUp,
    boolean acting,
    boolean reacting,
    boolean running,
    boolean moving) {}
