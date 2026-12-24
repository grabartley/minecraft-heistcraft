package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatSourceTest {

  @Test
  @DisplayName("every source is named in English for the heat panel")
  void everySourceHasText() {
    for (final HeatSource source : HeatSource.values()) {
      assertTrue(
          EnglishText.hasTextFor("heistcraft.hud.heat.source." + source.key()),
          "No text for " + source);
    }
  }

  @Test
  @DisplayName("the table below covers every source")
  void everySourceIsInTheTable() throws NoSuchMethodException {
    final CsvSource table =
        HeatSourceTest.class
            .getDeclaredMethod("heats", HeatSource.class, int.class)
            .getAnnotation(CsvSource.class);
    assertEquals(
        Stream.of(HeatSource.values()).map(HeatSource::name).collect(Collectors.toSet()),
        Stream.of(table.value()).map(row -> row.split(",")[0]).collect(Collectors.toSet()));
  }

  @Test
  @DisplayName("a cause names the player behind it, or nobody")
  void names() {
    final Optional<UUID> player = Optional.of(new UUID(0L, 1L));
    assertEquals(new HeatCause(HeatSource.TRIPWIRE, player), HeatSource.TRIPWIRE.by(player));
    assertEquals(
        new HeatCause(HeatSource.TRIPWIRE, Optional.empty()), HeatSource.TRIPWIRE.byNobody());
  }

  @ParameterizedTest
  @CsvSource({
    "TRESPASS,15",
    "PICKING_SEEN,15",
    "PICKPOCKETING_SEEN,15",
    "FIGHTING,15",
    "EXPLOSIVE_SEEN,15",
    "SNAPPED_PICK,20",
    "GAVE_UP,6",
    "EXTRA_BOX,8",
    "TRIPWIRE,12",
    "LOUD_MOVEMENT,1",
    "DOOR_KICKED,10",
    "SCULK_NOISE,6",
    "FOUND_OPEN,6",
    "PISTOL_SHOT,10",
    "HEAVY_SHOT,15",
    "BODY_FOUND,20",
    "GUARD_OUT,10",
    "GUARD_WOKE,0",
    "BLOOD,0",
    "LAMP_OUT,0",
    "BELL_RUNG,0",
    "DRILL,0",
    "TOP_PRIZE,0",
    "AUDITOR,0",
    "BREACHING_CHARGE,0",
    "EXPLOSIVE,0",
    "COVER_BLOWN,0"
  })
  @DisplayName("each source carries its own heat")
  void heats(final HeatSource source, final int heat) {
    assertEquals(heat, source.heat());
  }
}
