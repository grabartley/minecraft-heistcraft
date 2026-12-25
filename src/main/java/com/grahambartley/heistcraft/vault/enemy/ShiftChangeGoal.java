package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.Approach;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class ShiftChangeGoal extends GuardErrandGoal {

  private static final double SPEED = 0.8;
  private static final double BACK_WITHIN_SQUARED = 2.0;
  private static final double CLEAR_OF_POST_SQUARED = 64.0;
  private static final double JUMPS_UP = 1.125;
  private static final int STROLLS_TRIED = 8;
  private static final int STROLL_ACROSS = 16;
  private static final int STROLL_UP = 4;
  private static final int LOOKS_ABOUT_EVERY = 25;

  private final Approach approach = new Approach();
  private ShiftBreak.Phase phase;
  private BlockPos spot;
  private int untilLook;

  public ShiftChangeGoal(final CountingOrderEntity mob) {
    super(mob, SPEED);
  }

  @Override
  protected Optional<BlockPos> destination() {
    return mob.shiftBreak()
        .flatMap(
            onBreak ->
                switch (phaseOf(onBreak)) {
                  case WALK_OFF -> awayFromPost();
                  case EMPTY -> Optional.of(mob.getBlockPos());
                  case WALK_BACK -> back();
                });
  }

  @Override
  public void start() {
    phase = mob.shiftBreak().map(this::phaseOf).orElseThrow();
    approach.reset();
    super.start();
  }

  @Override
  public void stop() {
    mob.cutShiftBreakShort();
    mob.getNavigation().stop();
    spot = null;
    phase = null;
  }

  @Override
  public void tick() {
    mob.shiftBreak().ifPresent(this::carryOn);
  }

  private void carryOn(final ShiftBreak onBreak) {
    final boolean moveOn = phaseOf(onBreak) != phase;
    phase = phaseOf(onBreak);
    if (moveOn) {
      setOff();
    } else if (phase == ShiftBreak.Phase.WALK_BACK && isAtAStandstill(onBreak)) {
      goOnOrGiveUp();
    } else {
      super.tick();
    }
    if (phase != ShiftBreak.Phase.WALK_BACK && mob.getNavigation().isIdle()) {
      lookAbout();
    }
  }

  private boolean isAtAStandstill(final ShiftBreak onBreak) {
    return onBreak.isOver(mob.getWorld().getTime())
        && mob.isOnGround()
        && mob.getNavigation().isIdle();
  }

  private void goOnOrGiveUp() {
    final double left = Math.sqrt(mob.squaredDistanceTo(Vec3d.ofBottomCenter(bound())));
    if (approach.isStuck(bound(), left)) {
      mob.endShiftBreak();
    } else {
      setOff();
    }
  }

  private void lookAbout() {
    if (untilLook > 0) {
      untilLook--;
      return;
    }
    untilLook = LOOKS_ABOUT_EVERY;
    final Vec3d toward =
        mob.getEyePos().add(Vec3d.fromPolar(0.0f, mob.getRandom().nextFloat() * 360.0f));
    mob.getLookControl().lookAt(toward);
  }

  private ShiftBreak.Phase phaseOf(final ShiftBreak onBreak) {
    return mob.site().filter(site -> site.run().band().atLeast(HeatBand.ALARM)).isPresent()
        ? ShiftBreak.Phase.WALK_BACK
        : onBreak.at(mob.getWorld().getTime());
  }

  private Optional<BlockPos> back() {
    final BlockPos leftFrom = mob.leftFrom();
    if (mob.getBlockPos().getSquaredDistance(leftFrom) <= BACK_WITHIN_SQUARED) {
      mob.endShiftBreak();
      return Optional.empty();
    }
    return Optional.of(leftFrom);
  }

  private Optional<BlockPos> awayFromPost() {
    if (spot == null && canPlanAWay()) {
      spot = findSpot();
    }
    return Optional.ofNullable(spot);
  }

  private boolean canPlanAWay() {
    return mob.isOnGround() || mob.isInFluid();
  }

  private BlockPos findSpot() {
    BlockPos furthest = mob.getBlockPos();
    for (final BlockPos end : (Iterable<BlockPos>) reachable()::iterator) {
      if (fromPost(end) >= CLEAR_OF_POST_SQUARED) {
        return end;
      }
      furthest = fromPost(end) > fromPost(furthest) ? end : furthest;
    }
    return furthest;
  }

  private Stream<BlockPos> reachable() {
    return Stream.of(nearest(VaultFixture.BARRACKS), nearest(VaultFixture.ROUTE), strolls())
        .flatMap(places -> places)
        .flatMap(place -> pathTo(place).stream())
        .filter(path -> path.getLength() > 0)
        .map(path -> path.getNodePos(path.getLength() - 1));
  }

  @Override
  protected boolean willStep(final BlockPos from, final BlockPos onto) {
    return super.willStep(from, onto)
        && (phase == ShiftBreak.Phase.WALK_BACK || canClimbBack(onto, from));
  }

  private boolean canClimbBack(final BlockPos from, final BlockPos up) {
    return feetAt(up) - feetAt(from) <= JUMPS_UP;
  }

  private double feetAt(final BlockPos pos) {
    return LandPathNodeMaker.getFeetY(mob.getWorld(), pos);
  }

  private Stream<BlockPos> nearest(final VaultFixture kind) {
    return mob.site().map(site -> site.fixtures(kind)).orElse(List.of()).stream()
        .sorted(Comparator.comparingDouble(place -> place.getSquaredDistance(mob.getPos())));
  }

  private Stream<BlockPos> strolls() {
    return Stream.generate(() -> FuzzyTargeting.find(mob, STROLL_ACROSS, STROLL_UP))
        .limit(STROLLS_TRIED)
        .filter(Objects::nonNull)
        .map(BlockPos::ofFloored);
  }

  private double fromPost(final BlockPos place) {
    return place.getSquaredDistance(mob.leftFrom());
  }
}
