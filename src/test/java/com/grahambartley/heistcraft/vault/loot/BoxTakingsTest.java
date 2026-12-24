package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class BoxTakingsTest {

  @ParameterizedTest
  @CsvSource({
    "false,false,false,LOOTED",
    "false,false,true,LOOTED",
    "true,false,false,EXTRA_BOX",
    "false,true,false,TOP_PRIZE",
    "true,true,false,EXTRA_BOX TOP_PRIZE",
    "true,true,true,EXTRA_BOX TOP_PRIZE"
  })
  @DisplayName("taking a box commits every crime its rules name")
  void crimesOfABoxTaking(
      final boolean extraBox,
      final boolean topPrize,
      final boolean quietPrize,
      final String crimes) {
    final List<Crime> expected = Arrays.stream(crimes.split(" ")).map(Crime::valueOf).toList();
    assertEquals(expected, BoxTakings.crimesOf(new BoxTakeRules(extraBox, topPrize, quietPrize)));
  }

  @ParameterizedTest
  @EnumSource(DepositBoxKind.class)
  @DisplayName("a searched box is remembered for its player only when it is part of the loot")
  void searched(final DepositBoxKind kind) {
    final UUID player = new UUID(0, 1);
    final BlockPos box = new BlockPos(1, 2, 3);

    assertEquals(
        kind.countsTowardAllTheLoot() ? Set.of(box) : Set.of(),
        BoxTakings.searched(VaultRun.quiet(), player, box, kind).deedsOf(player).boxes());
  }
}
