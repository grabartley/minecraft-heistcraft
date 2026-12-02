package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickTier;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SettlementTest {

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return ServerConfigOptions.named(id).orElseThrow();
  }

  private static Map<ConfigOption<HeistCraftConfig>, String> inputs(final String... pairs) {
    final Map<ConfigOption<HeistCraftConfig>, String> inputs = new LinkedHashMap<>();
    for (int index = 0; index < pairs.length; index += 2) {
      inputs.put(option(pairs[index]), pairs[index + 1]);
    }
    return inputs;
  }

  @Test
  @DisplayName("no inputs settle on the base unchanged")
  void nothingSettlesOnTheBase() {
    final Settlement<HeistCraftConfig> settlement =
        Settlement.of(HeistCraftConfig.DEFAULT, Map.of());

    assertTrue(settlement.settled());
    assertEquals(HeistCraftConfig.DEFAULT, settlement.value());
  }

  @Test
  @DisplayName("raising both height bounds past the old maximum settles whichever comes first")
  void raisingBothBoundsSettlesInEitherOrder() {
    for (final Map<ConfigOption<HeistCraftConfig>, String> order :
        List.of(
            inputs("size.minDoorHeight", "6", "size.maxDoorHeight", "8"),
            inputs("size.maxDoorHeight", "8", "size.minDoorHeight", "6"))) {
      final Settlement<HeistCraftConfig> settlement =
          Settlement.of(HeistCraftConfig.DEFAULT, order);

      assertTrue(settlement.settled(), order.toString());
      assertEquals(6, settlement.value().multiBlock().minDoorHeight());
      assertEquals(8, settlement.value().multiBlock().maxDoorHeight());
    }
  }

  @Test
  @DisplayName("lowering every pick time settles even when the softest metal is named last")
  void loweringEveryPickTimeSettles() {
    final Settlement<HeistCraftConfig> settlement =
        Settlement.of(
            HeistCraftConfig.DEFAULT,
            inputs(
                LockOptions.pickDurationIdOf(PickTier.DIAMOND), "4",
                LockOptions.pickDurationIdOf(PickTier.IRON), "3",
                LockOptions.pickDurationIdOf(PickTier.COPPER), "2",
                LockOptions.pickDurationIdOf(PickTier.GOLD), "1"));

    assertTrue(settlement.settled());
    assertEquals(new PickDurations(1, 2, 3, 4), settlement.value().locks().picking().durations());
  }

  @Test
  @DisplayName(
      "an input no order can satisfy is reported against its option, and the rest still land")
  void anImpossibleInputIsReported() {
    final Settlement<HeistCraftConfig> settlement =
        Settlement.of(
            HeistCraftConfig.DEFAULT,
            inputs("size.minDoorHeight", "9", "locks.keyringCapacity", "20"));

    assertFalse(settlement.settled());
    assertEquals(
        List.of(option("size.minDoorHeight")), List.copyOf(settlement.problems().keySet()));
    assertEquals(20, settlement.value().locks().keyringCapacity());
    assertEquals(
        settlement.problems().get(option("size.minDoorHeight")),
        settlement.firstProblem().orElseThrow());
  }

  @Test
  @DisplayName(
      "a settled result is an accepted change, and an unsettled one is refused with its first problem")
  void becomesAChange() {
    final Settlement<HeistCraftConfig> settled =
        Settlement.of(HeistCraftConfig.DEFAULT, inputs("locks.keyringCapacity", "20"));
    final Settlement<HeistCraftConfig> unsettled =
        Settlement.of(HeistCraftConfig.DEFAULT, inputs("locks.keyringCapacity", "none"));

    assertEquals(
        settled.value(), assertInstanceOf(ConfigChange.Accepted.class, settled.asChange()).value());
    assertEquals(
        unsettled.firstProblem(),
        Optional.of(assertInstanceOf(ConfigChange.Rejected.class, unsettled.asChange()).reason()));
  }
}
