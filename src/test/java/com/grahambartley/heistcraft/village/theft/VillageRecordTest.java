package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VillageRecordTest {

  private static final long DAY = 24000L;
  private static final UUID ANNA = new UUID(0L, 1L);
  private static final UUID BEN = new UUID(0L, 2L);
  private static final Village VILLAGE = new Village(7L, new BlockBox(0, 60, 0, 99, 79, 49));

  @Test
  @DisplayName("each player has their own grudge")
  void perPlayer() {
    final VillageRecord record = VillageRecord.of(VILLAGE).change(ANNA, grudge -> grudge.plus(25));
    assertEquals(25, record.against(ANNA).value());
    assertEquals(Grudge.NONE, record.against(BEN));
  }

  @Test
  @DisplayName("a golem comes at most once a day")
  void golemOnceADay() {
    final VillageRecord record = VillageRecord.of(VILLAGE).golemCame();
    assertFalse(record.passed(DAY - 1, 20).golemMayCome());
    assertTrue(record.passed(DAY, 20).golemMayCome());
  }

  @Test
  @DisplayName("a grudge that reached 0 is kept until the player has been told")
  void keptUntilTold() {
    final VillageRecord faded =
        VillageRecord.of(VILLAGE).change(ANNA, grudge -> grudge.plus(20)).passed(DAY, 20);
    assertTrue(faded.against(ANNA).isForgiven());
    assertFalse(faded.isBlank());
    assertTrue(faded.forgetting(ANNA).isBlank());
  }
}
