package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.body.BodyState;

public record EnemyCues(
    BodyState body,
    boolean carried,
    boolean hurt,
    boolean windingUp,
    boolean acting,
    boolean reacting,
    boolean pocketPicked,
    boolean running,
    boolean moving) {}
