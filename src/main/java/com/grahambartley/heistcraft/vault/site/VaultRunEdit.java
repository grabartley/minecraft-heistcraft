package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;

final class VaultRunEdit {

  int heat;
  int coolingTenths;
  HeatBand band;
  long lastInsideTick;
  long failsafeAtTick;
  int failsafeStage;
  long failsafeProgress;
  long clockStartedDay;
  boolean retired;
  boolean garrisoned;
  Set<UUID> sharesTaken;
  Set<UUID> getawaysOwed;
  Map<UUID, Integer> boxesLooted;
  Map<UUID, Long> heldUntil;
  Set<BlockPos> cutBells;
  Set<UUID> quietPrizes;
  Map<UUID, Integer> wardSeconds;
  Map<UUID, Set<UUID>> workedWith;
  Map<UUID, HeistClock> clocks;
  Set<UUID> shownOut;
  Set<UUID> bonusesPaid;
  Map<UUID, HeistDeeds> deeds;
  Map<UUID, PickedPocket> pockets;
  Optional<UUID> heatRaisedBy;
  ShiftTurns shiftTurns;

  VaultRunEdit(final VaultRun run) {
    this.heat = run.heat();
    this.coolingTenths = run.coolingTenths();
    this.band = run.band();
    this.lastInsideTick = run.lastInsideTick();
    this.failsafeAtTick = run.failsafeAtTick();
    this.failsafeStage = run.failsafeStage();
    this.failsafeProgress = run.failsafeProgress();
    this.clockStartedDay = run.clockStartedDay();
    this.retired = run.retired();
    this.garrisoned = run.garrisoned();
    this.sharesTaken = run.sharesTaken();
    this.getawaysOwed = run.getawaysOwed();
    this.boxesLooted = run.boxesLooted();
    this.heldUntil = run.heldUntil();
    this.cutBells = run.cutBells();
    this.quietPrizes = run.quietPrizes();
    this.wardSeconds = run.wardSeconds();
    this.workedWith = run.workedWith();
    this.clocks = run.clocks();
    this.shownOut = run.shownOut();
    this.bonusesPaid = run.bonusesPaid();
    this.deeds = run.deeds();
    this.pockets = run.pockets();
    this.heatRaisedBy = run.heatRaisedBy();
    this.shiftTurns = run.shiftTurns();
  }

  VaultRun toRun() {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        clockStartedDay,
        retired,
        garrisoned,
        sharesTaken,
        getawaysOwed,
        boxesLooted,
        heldUntil,
        cutBells,
        quietPrizes,
        wardSeconds,
        workedWith,
        clocks,
        shownOut,
        bonusesPaid,
        deeds,
        pockets,
        heatRaisedBy,
        shiftTurns);
  }
}
