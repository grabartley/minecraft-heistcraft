package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class QuietRunTest {

  private static final UUID PLAYER = new UUID(0L, 1L);

  private static VaultRun started() {
    return VaultRun.quiet().withClocksStarted(List.of(PLAYER), Set.of(PLAYER), 0L, 0L);
  }

  @ParameterizedTest
  @CsvSource({
    "0,QUIET,ON",
    "30,STIRRING,SLIPPING",
    "70,ALARM,LOCKERS_OPEN",
    "95,FAILSAFE,LOCKERS_OPEN"
  })
  @DisplayName("before the prize the line follows the band, whether or not the clock has started")
  void followsTheBand(final int heat, final HeatBand band, final QuietRun expected) {
    assertEquals(expected, QuietRun.of(VaultRun.quiet().withHeat(heat, band), PLAYER));
    assertEquals(expected, QuietRun.of(started().withHeat(heat, band), PLAYER));
  }

  @Test
  @DisplayName("a prize taken at quiet heat is banked until an alarm")
  void banked() {
    final VaultRun taken = started().withGetawayOwed(PLAYER).withQuietPrize(PLAYER);

    assertEquals(QuietRun.BANKED, QuietRun.of(taken, PLAYER));
    assertEquals(QuietRun.BANKED, QuietRun.of(taken.withHeat(30, HeatBand.STIRRING), PLAYER));
    final VaultRun alarmed = taken.withHeat(70, HeatBand.ALARM);
    assertEquals(QuietRun.LOCKERS_OPEN, QuietRun.of(alarmed, PLAYER));
    assertEquals(QuietRun.GONE, QuietRun.of(alarmed.withHeat(0, HeatBand.QUIET), PLAYER));
  }

  @Test
  @DisplayName("the line stays away once an alarm has rung on the clock, however quiet it gets")
  void goneAfterAnAlarm() {
    final VaultRun calm = started().withHeat(70, HeatBand.ALARM).withHeat(0, HeatBand.QUIET);

    assertEquals(QuietRun.GONE, QuietRun.of(calm, PLAYER));
  }

  @Test
  @DisplayName("an alarm that ended before the clock started leaves the quiet run open")
  void alarmBeforeTheClock() {
    final VaultRun calm =
        VaultRun.quiet()
            .withHeat(70, HeatBand.ALARM)
            .withHeat(0, HeatBand.QUIET)
            .withClocksStarted(List.of(PLAYER), Set.of(PLAYER), 0L, 0L);

    assertEquals(QuietRun.ON, QuietRun.of(calm, PLAYER));
  }

  @Test
  @DisplayName("a prize taken above quiet heat ends the chance")
  void loudPrize() {
    final VaultRun taken = started().withHeat(30, HeatBand.STIRRING).withGetawayOwed(PLAYER);

    assertEquals(QuietRun.GONE, QuietRun.of(taken, PLAYER));
  }

  @ParameterizedTest
  @EnumSource(value = QuietRun.class, names = "GONE", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every line the panel shows has text")
  void hasText(final QuietRun state) {
    assertTrue(state.isShown());
    assertTrue(EnglishText.hasTextFor("heistcraft.hud.heat.quiet." + state.key()));
  }

  @Test
  @DisplayName("a run that can no longer be quiet shows no line")
  void goneShowsNothing() {
    assertFalse(QuietRun.GONE.isShown());
  }

  @ParameterizedTest
  @EnumSource(HeatBand.class)
  @DisplayName("every band has text on the heat panel")
  void bandHasText(final HeatBand band) {
    assertTrue(EnglishText.hasTextFor("heistcraft.hud.heat.band." + band.asString()));
  }
}
