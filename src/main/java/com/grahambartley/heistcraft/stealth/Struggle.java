package com.grahambartley.heistcraft.stealth;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

final class Struggle {

  static final int TICKS = 40;
  static final double REACH = 2.0;
  private static final double SLACK = 0.5;

  private final ServerPlayerEntity attacker;
  private final LivingEntity victim;
  private final Hand hand;
  private int held;

  Struggle(final ServerPlayerEntity attacker, final LivingEntity victim, final Hand hand) {
    this.attacker = attacker;
    this.victim = victim;
    this.hand = hand;
  }

  ServerPlayerEntity attacker() {
    return attacker;
  }

  LivingEntity victim() {
    return victim;
  }

  Hand hand() {
    return hand;
  }

  boolean goesOn() {
    return attacker.isAlive()
        && !attacker.isRemoved()
        && attacker.isUsingItem()
        && attacker.getActiveHand() == hand
        && attacker.getActiveItem().getItem() instanceof FibreWireItem
        && victim.isAlive()
        && !victim.isRemoved()
        && victim.getWorld() == attacker.getWorld()
        && gap(attacker.getBoundingBox(), victim.getBoundingBox()) <= REACH + SLACK;
  }

  boolean finishes() {
    return ++held >= TICKS;
  }

  static double gap(final Box one, final Box other) {
    return Math.sqrt(
        MathHelper.square(apart(one.minX, one.maxX, other.minX, other.maxX))
            + MathHelper.square(apart(one.minY, one.maxY, other.minY, other.maxY))
            + MathHelper.square(apart(one.minZ, one.maxZ, other.minZ, other.maxZ)));
  }

  private static double apart(
      final double min, final double max, final double otherMin, final double otherMax) {
    return Math.max(0.0, Math.max(otherMin - max, min - otherMax));
  }
}
