package com.grahambartley.heistcraft.client.gui.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.CoverPayload;
import com.grahambartley.heistcraft.network.VaultHeatPayload;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import com.grahambartley.heistcraft.vault.heat.CleanRun;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeatReadoutTest {

  private static VaultHeatPayload rise(final HeatSource source, final int rise) {
    return new VaultHeatPayload(
        true, 40, HeatBand.STIRRING, 25, 60, 90, CleanRun.SLIPPING, Optional.of(source), rise);
  }

  private static VaultHeatPayload cooled() {
    return new VaultHeatPayload(
        true, 39, HeatBand.STIRRING, 25, 60, 90, CleanRun.SLIPPING, Optional.empty(), -1);
  }

  @Test
  @DisplayName("each rise adds a line naming its cause")
  void risesAddLines() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 10L);
    assertEquals(List.of(new HeatRiseLine(HeatSource.TRESPASS, 15, 10L)), readout.linesAt(10L));
  }

  @Test
  @DisplayName("repeat causes share one line, so footsteps never fill the screen")
  void repeatsShareALine() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.LOUD_MOVEMENT, 1), 10L);
    readout.receive(rise(HeatSource.LOUD_MOVEMENT, 1), 12L);
    assertEquals(List.of(new HeatRiseLine(HeatSource.LOUD_MOVEMENT, 2, 12L)), readout.linesAt(12L));
  }

  @Test
  @DisplayName("a repeat of an expired cause starts a fresh line")
  void expiredLinesDoNotAddUp() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 0L);
    readout.receive(rise(HeatSource.TRESPASS, 15), HeatRiseLine.SHOWN_TICKS);
    assertEquals(
        List.of(new HeatRiseLine(HeatSource.TRESPASS, 15, HeatRiseLine.SHOWN_TICKS)),
        readout.linesAt(HeatRiseLine.SHOWN_TICKS));
  }

  @Test
  @DisplayName("only the latest few lines stay")
  void keepsTheLatest() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 1), 1L);
    readout.receive(rise(HeatSource.TRIPWIRE, 1), 2L);
    readout.receive(rise(HeatSource.FIGHTING, 1), 3L);
    readout.receive(rise(HeatSource.DRILL, 1), 4L);
    assertEquals(
        List.of(HeatSource.TRIPWIRE, HeatSource.FIGHTING, HeatSource.DRILL),
        readout.linesAt(4L).stream().map(HeatRiseLine::source).toList());
  }

  @Test
  @DisplayName("lines drop off after their time")
  void linesExpire() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 0L);
    assertTrue(readout.linesAt(HeatRiseLine.SHOWN_TICKS).isEmpty());
  }

  @Test
  @DisplayName("cooling updates the reading with no line and no jolt")
  void coolingIsQuiet() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(cooled(), 10L);
    assertEquals(39, readout.reading().heat());
    assertTrue(readout.linesAt(10L).isEmpty());
    assertEquals(0, readout.joltAt(10L));
  }

  @Test
  @DisplayName("a rise jolts the panel briefly")
  void risesJolt() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 10L);
    assertNotEquals(0, readout.joltAt(10L));
    assertEquals(0, readout.joltAt(10L + HeatReadout.JOLT_TICKS));
  }

  @Test
  @DisplayName("leaving hides the panel and forgets the lines")
  void leavingClears() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 10L);
    readout.receive(VaultHeatPayload.OUTSIDE, 11L);
    assertFalse(readout.reading().inside());
    assertTrue(readout.linesAt(11L).isEmpty());
  }

  @Test
  @DisplayName("clearing returns to outside")
  void clearing() {
    final HeatReadout readout = new HeatReadout();
    readout.receive(rise(HeatSource.TRESPASS, 15), 10L);
    readout.clear();
    assertEquals(VaultHeatPayload.OUTSIDE, readout.reading());
  }

  @Test
  @DisplayName("a cover reading is kept until the next one")
  void keepsTheCover() {
    final HeatReadout readout = new HeatReadout();
    final CoverPayload held = new CoverPayload(CoverState.HELD, 40);
    readout.receiveCover(held);
    readout.receive(rise(HeatSource.TRESPASS, 15), 10L);
    assertEquals(held, readout.cover());
  }

  @Test
  @DisplayName("leaving the vault or clearing hides the cover panel")
  void leavingHidesTheCover() {
    final HeatReadout readout = new HeatReadout();
    readout.receiveCover(new CoverPayload(CoverState.BLOWN, 100));
    readout.receive(VaultHeatPayload.OUTSIDE, 11L);
    assertEquals(CoverPayload.NONE, readout.cover());
    readout.receiveCover(new CoverPayload(CoverState.HELD, 10));
    readout.clear();
    assertEquals(CoverPayload.NONE, readout.cover());
  }
}
