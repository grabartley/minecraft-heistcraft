package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.Optional;

public enum Crime {
  TRESPASS(HeatSource.TRESPASS, false, true),
  PICKING(HeatSource.PICKING_SEEN, false, true),
  PICKPOCKETING(HeatSource.PICKPOCKETING_SEEN, false, true),
  FIGHTING(HeatSource.FIGHTING, false, false),
  KILLING(HeatSource.FIGHTING, false, false),
  FIRED_GUN(HeatSource.FIGHTING, false, false),
  EXPLOSIVE(HeatSource.EXPLOSIVE_SEEN, false, false),
  LOOTED(null, false, false),
  EXTRA_BOX(HeatSource.EXTRA_BOX, false, false),
  TOP_PRIZE(HeatSource.TOP_PRIZE, true, false),
  SNAPPED_PICK(HeatSource.SNAPPED_PICK, false, false),
  GAVE_UP(HeatSource.GAVE_UP, false, false),
  VILLAGE_THEFT(Onlookers.VILLAGE);

  private final HeatSource heat;
  private final boolean raisesToAlarm;
  private final boolean goesOn;
  private final Onlookers mindedBy;

  Crime(final HeatSource heat, final boolean raisesToAlarm, final boolean goesOn) {
    this(heat, raisesToAlarm, goesOn, Onlookers.ORDER);
  }

  Crime(final Onlookers mindedBy) {
    this(null, false, false, mindedBy);
  }

  Crime(
      final HeatSource heat,
      final boolean raisesToAlarm,
      final boolean goesOn,
      final Onlookers mindedBy) {
    this.heat = heat;
    this.raisesToAlarm = raisesToAlarm;
    this.goesOn = goesOn;
    this.mindedBy = mindedBy;
  }

  public Onlookers mindedBy() {
    return mindedBy;
  }

  public Optional<HeatSource> heat() {
    return Optional.ofNullable(heat);
  }

  public boolean raisesToAlarm() {
    return raisesToAlarm;
  }

  public boolean isGrave() {
    return this == TOP_PRIZE || this == KILLING;
  }

  public boolean goesOn() {
    return goesOn;
  }
}
