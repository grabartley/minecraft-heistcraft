package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CoverBlowingTest {

  @ParameterizedTest(name = "rank {0}, blown before {1}")
  @CsvSource({"0, false, ALARM", "0, true, ALARM", "1, false, STIRRING", "1, true, ALARM"})
  @DisplayName("only the first blown cover of a run is softened, and only with Nothing To See")
  void bandFor(final int rank, final boolean blownBefore, final HeatBand band) {
    assertEquals(
        band,
        CoverBlowing.bandFor(
            SkilledPlayers.knowing("con/nothing_to_see", rank),
            blownBefore ? HeistDeeds.NONE.withCoverBlown() : HeistDeeds.NONE));
  }
}
