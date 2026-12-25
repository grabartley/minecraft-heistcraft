package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

@ExtendWith(MinecraftBootstrapExtension.class)
class ShiftChangeGoalTest {

  private static final long BEGAN = 1_000L;
  private static final BlockPos LEFT_FROM = new BlockPos(0, 64, 0);

  private final CountingOrderEntity mob = mock(CountingOrderEntity.class);
  private final EntityNavigation navigation = mock(EntityNavigation.class);
  private final World world = mock(World.class);
  private final VaultSite site = mock(VaultSite.class);
  private final VaultRun run = mock(VaultRun.class);
  private final ShiftChangeGoal goal = new ShiftChangeGoal(mob);

  @BeforeEach
  void onAShiftChange() {
    when(mob.getNavigation()).thenReturn(navigation);
    when(mob.getWorld()).thenReturn(world);
    when(mob.getLookControl()).thenReturn(mock(LookControl.class));
    when(mob.getRandom()).thenReturn(Random.create(1L));
    when(mob.getEyePos()).thenReturn(Vec3d.ofCenter(LEFT_FROM));
    when(mob.isInWalkTargetRange(any())).thenReturn(true);
    when(mob.isOnGround()).thenReturn(true);
    when(mob.leftFrom()).thenReturn(LEFT_FROM);
    when(mob.shiftBreak()).thenReturn(Optional.of(new ShiftBreak(BEGAN)));
    when(mob.site()).thenReturn(Optional.of(site));
    when(site.run()).thenReturn(run);
    when(run.band()).thenReturn(HeatBand.QUIET);
    leadsTo(LEFT_FROM, LEFT_FROM);
    standAt(LEFT_FROM);
    after(0L);
  }

  private void standAt(final BlockPos pos) {
    when(mob.getBlockPos()).thenReturn(pos);
    when(mob.getPos()).thenReturn(pos.toBottomCenterPos());
  }

  private void after(final long ticks) {
    when(world.getTime()).thenReturn(BEGAN + ticks);
  }

  private void barracks(final BlockPos... places) {
    when(site.fixtures(VaultFixture.BARRACKS)).thenReturn(List.of(places));
    List.of(places).forEach(place -> leadsTo(place, place));
  }

  private void leadsTo(final BlockPos place, final BlockPos end) {
    final Path path = mock(Path.class);
    when(path.getLength()).thenReturn(1);
    when(path.getNodePos(0)).thenReturn(end);
    when(navigation.findPathTo(
            (double) place.getX(), (double) place.getY(), (double) place.getZ(), 1))
        .thenReturn(path);
  }

  private BlockPos headsFor() {
    clearInvocations(navigation);
    assertTrue(goal.canStart());
    goal.start();
    final ArgumentCaptor<Path> along = ArgumentCaptor.forClass(Path.class);
    verify(navigation).startMovingAlong(along.capture(), anyDouble());
    return along.getValue().getNodePos(0);
  }

  @ParameterizedTest(name = "barracks {0} and {1} blocks off: goes {2}")
  @CsvSource({"20, 12, 12", "5, 12, 12", "7, 8, 8", "8, 30, 8"})
  @DisplayName("he walks to the nearest barracks at least 8 blocks from where he left")
  void walksToTheBarracks(final int one, final int other, final int expected) {
    barracks(LEFT_FROM.east(one), LEFT_FROM.west(other));
    final BlockPos heading = headsFor();
    assertEquals(expected, Math.abs(heading.getX()));
  }

  @Test
  @DisplayName("barracks he can only get part way to count from where the way there ends")
  void judgesByWhereTheWayEnds() {
    final BlockPos walledOff = LEFT_FROM.east(10);
    final BlockPos open = LEFT_FROM.west(14);
    barracks(walledOff, open);
    leadsTo(walledOff, LEFT_FROM.east(3));
    assertEquals(open, headsFor());
  }

  @ParameterizedTest(name = "strolls of {0} and {1} blocks: goes {2}")
  @CsvSource({"3, 12, 12", "9, 14, 9", "3, 6, 6", "6, 3, 6"})
  @DisplayName("without barracks he strolls 8 blocks off, or as far as he can get")
  void strollsWithoutBarracks(final int one, final int other, final int expected) {
    barracks();
    leadsTo(LEFT_FROM.east(one), LEFT_FROM.east(one));
    leadsTo(LEFT_FROM.east(other), LEFT_FROM.east(other));
    try (MockedStatic<FuzzyTargeting> strolls = mockStatic(FuzzyTargeting.class)) {
      strolls
          .when(() -> FuzzyTargeting.findFrom(eq(mob), anyInt(), anyInt(), any()))
          .thenReturn(Vec3d.ofCenter(LEFT_FROM.east(one)), Vec3d.ofCenter(LEFT_FROM.east(other)));
      assertEquals(LEFT_FROM.east(expected), headsFor());
    }
  }

  @Test
  @DisplayName("he stays away until 20 seconds are up, then goes back to where he left")
  void goesBack() {
    final BlockPos away = LEFT_FROM.east(12);
    barracks(away);
    headsFor();
    standAt(away);
    after(399L);
    assertEquals(away, headsFor());
    after(400L);
    assertEquals(LEFT_FROM, headsFor());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(
      value = HeatBand.class,
      names = {"ALARM", "FAILSAFE"})
  @DisplayName("an alarm sends him back at once")
  void alarmSendsHimBack(final HeatBand band) {
    final BlockPos away = LEFT_FROM.east(12);
    barracks(away);
    standAt(away);
    when(run.band()).thenReturn(band);
    assertEquals(LEFT_FROM, headsFor());
  }

  @Test
  @DisplayName("his shift change ends when he is back")
  void endsWhenBack() {
    after(450L);
    standAt(LEFT_FROM.north());
    assertFalse(goal.canStart());
    verify(mob).endShiftBreak();
  }

  @ParameterizedTest(name = "stuck {0} ticks in: gives up {1}")
  @CsvSource({"450, false", "599, false", "600, true"})
  @DisplayName("a guard who cannot get back gives up only once his 30 seconds are over")
  void givesUpWhenStuck(final long elapsed, final boolean givesUp) {
    standAt(LEFT_FROM.east(12));
    when(mob.squaredDistanceTo(any(Vec3d.class))).thenReturn(144.0);
    when(navigation.isIdle()).thenReturn(true);
    after(elapsed);
    assertTrue(goal.canStart());
    goal.start();
    for (int tick = 0; tick < 200; tick++) {
      goal.tick();
    }
    verify(mob, givesUp ? atLeastOnce() : never()).endShiftBreak();
  }

  @Test
  @DisplayName("something more pressing sends him back to his post afterwards")
  void interruptedHeGoesBack() {
    goal.stop();
    verify(mob).cutShiftBreakShort();
    verify(navigation, never()).startMovingAlong(any(), anyDouble());
  }
}
