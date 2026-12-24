package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HeistSkillsTest {

  @Test
  @DisplayName("one Waystation pays the first point")
  void firstPoint() {
    assertEquals(
        ShippedVaultTypes.of(VaultTypes.key("waystation")).skillExperience(),
        HeistSkills.CURVE.cost(0));
  }

  @ParameterizedTest
  @CsvSource({"0, 200", "1, 202", "2, 204", "29, 267", "89, 485"})
  @DisplayName("each point costs 1% more than the one before")
  void pointCosts(final int pointsEarned, final int cost) {
    assertEquals(cost, HeistSkills.CURVE.cost(pointsEarned));
  }

  @ParameterizedTest
  @CsvSource({"30, 14", "90, 56"})
  @DisplayName("about 14 average heists fill one tree, and about 56 fill all three")
  void heistsToFill(final int points, final double heists) {
    final double average =
        ShippedVaultTypes.all().values().stream()
            .mapToInt(VaultType::skillExperience)
            .average()
            .orElseThrow();
    final int experience = IntStream.range(0, points).map(HeistSkills.CURVE::cost).sum();
    assertEquals(heists, experience / average, 1.0);
  }
}
