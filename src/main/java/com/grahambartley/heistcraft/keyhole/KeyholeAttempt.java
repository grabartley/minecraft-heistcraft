package com.grahambartley.heistcraft.keyhole;

public record KeyholeAttempt(
    boolean bound,
    boolean holdingAKey,
    boolean hasMatchingKey,
    boolean sneaking,
    boolean holdingALockpick,
    boolean pickableMetal) {}
