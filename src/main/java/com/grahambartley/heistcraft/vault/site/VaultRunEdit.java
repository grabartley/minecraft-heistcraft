package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.Map;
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
  long lastRobbedDay;
  boolean retired;
  boolean garrisoned;
  Set<UUID> sharesTaken;
  Set<UUID> getawaysOwed;
  Map<UUID, Integer> boxesLooted;
  Map<UUID, Long> heldUntil;
  Set<BlockPos> cutBells;
  Set<UUID> cleanRuns;
  Map<UUID, Integer> wardSeconds;
  Map<UUID, Set<UUID>> workedWith;
  Map<UUID, Integer> owedCrews;

  VaultRunEdit(final VaultRun run) {
    this.heat = run.heat();
    this.coolingTenths = run.coolingTenths();
    this.band = run.band();
    this.lastInsideTick = run.lastInsideTick();
    this.failsafeAtTick = run.failsafeAtTick();
    this.failsafeStage = run.failsafeStage();
    this.failsafeProgress = run.failsafeProgress();
    this.lastRobbedDay = run.lastRobbedDay();
    this.retired = run.retired();
    this.garrisoned = run.garrisoned();
    this.sharesTaken = run.sharesTaken();
    this.getawaysOwed = run.getawaysOwed();
    this.boxesLooted = run.boxesLooted();
    this.heldUntil = run.heldUntil();
    this.cutBells = run.cutBells();
    this.cleanRuns = run.cleanRuns();
    this.wardSeconds = run.wardSeconds();
    this.workedWith = run.workedWith();
    this.owedCrews = run.owedCrews();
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
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        getawaysOwed,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns,
        wardSeconds,
        workedWith,
        owedCrews);
  }
}
