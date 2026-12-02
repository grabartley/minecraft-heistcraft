package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultBiomeShunTest {

  @ParameterizedTest
  @CsvSource({"0, 1", "16, 9", "96, 169"})
  void samplesAGridOfColumnsOutToItsReach(final int reach, final int count) {
    final List<int[]> columns = VaultBiomeShun.columnsAround(100, -200, reach);
    assertEquals(count, columns.size());
    assertTrue(
        columns.stream()
            .allMatch(
                column ->
                    Math.abs(column[0] - 100) <= reach && Math.abs(column[1] + 200) <= reach));
  }
}
