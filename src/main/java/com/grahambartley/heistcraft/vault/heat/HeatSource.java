package com.grahambartley.heistcraft.vault.heat;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;

public enum HeatSource {
  GAVE_UP(6),
  SNAPPED_PICK(20),
  TRESPASS(15),
  PICKING_SEEN(15),
  PICKPOCKETING_SEEN(15),
  FIGHTING(15),
  EXPLOSIVE_SEEN(15),
  TRIPWIRE(12),
  DOOR_KICKED(10),
  LOUD_MOVEMENT(1),
  PISTOL_SHOT(10),
  HEAVY_SHOT(15),
  BODY_FOUND(20),
  GUARD_OUT(10),
  EXTRA_BOX(8),
  SCULK_NOISE(6),
  FOUND_OPEN(6),
  GUARD_WOKE(0),
  BLOOD(0),
  LAMP_OUT(0),
  BELL_RUNG(0),
  DRILL(0),
  TOP_PRIZE(0),
  AUDITOR(0),
  BREACHING_CHARGE(0),
  EXPLOSIVE(0),
  COVER_BLOWN(0);

  private final int heat;

  HeatSource(final int heat) {
    this.heat = heat;
  }

  public int heat() {
    return heat;
  }

  public HeatCause by(@Nullable final Entity who) {
    return by(
        who instanceof PlayerEntity player ? Optional.of(player.getUuid()) : Optional.empty());
  }

  public HeatCause by(final Optional<UUID> player) {
    return new HeatCause(this, player);
  }

  public HeatCause byNobody() {
    return by(Optional.empty());
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
