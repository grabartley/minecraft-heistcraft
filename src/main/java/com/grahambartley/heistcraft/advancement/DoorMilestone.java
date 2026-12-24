package com.grahambartley.heistcraft.advancement;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum DoorMilestone implements StringIdentifiable {
  DOOR_CRAFTED("door_crafted"),
  KNOCKED("knocked"),
  DOORBELL_RUNG("doorbell_rung"),
  DOORBELL_DITCHED("doorbell_ditched"),
  LOCKED_DOOR_TRIED_WITH_KEY("locked_door_tried_with_key"),
  PICK_SNAPPED("pick_snapped"),
  PICK_REFUSED("pick_refused"),
  KEYRING_FILLED("keyring_filled"),
  PET_DOOR_SEEN("pet_door_seen"),
  DRAWBRIDGE_CROSSED("drawbridge_crossed"),
  GATE_RAISED("gate_raised"),
  KEYHOLE_DOOR_OPENED("keyhole_door_opened"),
  ALARMED_LOCK_FITTED("alarmed_lock_fitted"),
  ALARM_HEARD_WITH_KEY("alarm_heard_with_key"),
  CAMOUFLAGE_LOCKED("camouflage_locked"),
  BIG_HATCH_PLACED("big_hatch_placed"),
  FELL_THROUGH_HATCH("fell_through_hatch"),
  VAULT_ENTERED("vault_entered"),
  VAULT_ROBBED_QUIET("vault_robbed_quiet"),
  VAULT_DOOR_DRILLED("vault_door_drilled"),
  BANK_LEVELS_LOOTED("bank_levels_looted"),
  FLOOD_ESCAPED("flood_escaped"),
  POUR_ESCAPED("pour_escaped"),
  RESERVE_ROBBED_QUIET("reserve_robbed_quiet"),
  AUDITOR_DEFEATED("auditor_defeated"),
  VAULT_RETIRED("vault_retired"),
  SKILL_LEARNED("skill_learned"),
  SKILL_TREE_MASTERED("skill_tree_mastered");

  public static final Codec<DoorMilestone> CODEC =
      StringIdentifiable.createCodec(DoorMilestone::values);

  private final String name;

  DoorMilestone(final String name) {
    this.name = name;
  }

  @Override
  public String asString() {
    return name;
  }
}
