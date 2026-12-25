package com.grahambartley.heistcraft.vault.site;

import java.util.Set;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

final class HeistDeedsEdit {

  Set<BlockPos> boxes;
  Set<Identifier> uniques;
  int emeralds;
  boolean loud;
  boolean disguised;
  int downs;
  int deaths;
  int skillExperience;
  boolean openedDepositBox;
  boolean coverBlown;
  boolean lastStood;

  HeistDeedsEdit(final HeistDeeds deeds) {
    this.boxes = deeds.boxes();
    this.uniques = deeds.uniques();
    this.emeralds = deeds.emeralds();
    this.loud = deeds.loud();
    this.disguised = deeds.disguised();
    this.downs = deeds.downs();
    this.deaths = deeds.deaths();
    this.skillExperience = deeds.skillExperience();
    this.openedDepositBox = deeds.openedDepositBox();
    this.coverBlown = deeds.coverBlown();
    this.lastStood = deeds.lastStood();
  }

  HeistDeeds toDeeds() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown,
        lastStood);
  }
}
