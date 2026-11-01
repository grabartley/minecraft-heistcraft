package com.grahambartley.moredoors.vault.enemy;

public record EnemyCues(
    boolean dead,
    boolean hurt,
    boolean windingUp,
    boolean acting,
    boolean running,
    boolean moving) {}
