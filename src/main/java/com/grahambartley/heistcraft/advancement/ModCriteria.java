package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModCriteria {

  public static final DoorMilestoneCriterion MILESTONE = new DoorMilestoneCriterion();
  public static final DoorPlacedCriterion DOOR_PLACED = new DoorPlacedCriterion();
  public static final DoorOpenedCriterion DOOR_OPENED = new DoorOpenedCriterion();
  public static final LockActionCriterion LOCK_ACTION = new LockActionCriterion();
  public static final LockPickedCriterion LOCK_PICKED = new LockPickedCriterion();

  private ModCriteria() {}

  public static void register() {
    register("milestone", MILESTONE);
    register("door_placed", DOOR_PLACED);
    register("door_opened", DOOR_OPENED);
    register("lock_action", LOCK_ACTION);
    register("lock_picked", LOCK_PICKED);
  }

  private static void register(final String name, final Criterion<?> criterion) {
    Registry.register(Registries.CRITERION, Identifier.of(HeistCraft.MOD_ID, name), criterion);
  }
}
