package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.hold.Reach;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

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
        && Reach.gap(attacker.getBoundingBox(), victim.getBoundingBox()) <= REACH + SLACK;
  }

  boolean finishes() {
    return ++held >= TICKS;
  }
}
