package com.grahambartley.heistcraft.gate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GateLeverPlacingTest {

  private static final BlockPos GATE = new BlockPos(0, 64, 0);
  private static final List<BlockPos> CELLS = List.of(GATE, GATE.east(), GATE.east(2));
  private static final Optional<GlobalPos> LINK =
      Optional.of(GlobalPos.create(World.OVERWORLD, GATE));
  private static final int RANGE = 16;

  private static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of("in reach", LINK, CELLS, GATE.south(16), Optional.empty()),
        Arguments.of("in reach of a far cell", LINK, CELLS, GATE.east(18), Optional.empty()),
        Arguments.of(
            "past the range",
            LINK,
            CELLS,
            GATE.south(17),
            Optional.of(RefusalReason.GATE_LEVER_TOO_FAR)),
        Arguments.of(
            "no link",
            Optional.empty(),
            List.of(),
            GATE.south(),
            Optional.of(RefusalReason.GATE_LEVER_UNLINKED)),
        Arguments.of(
            "another dimension",
            Optional.of(GlobalPos.create(World.NETHER, GATE)),
            CELLS,
            GATE.south(),
            Optional.of(RefusalReason.GATE_LEVER_TOO_FAR)),
        Arguments.of(
            "a gate that is gone",
            LINK,
            List.of(),
            GATE.south(),
            Optional.of(RefusalReason.GATE_MISSING)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("cases")
  @DisplayName("placing asks for a link and a gate in reach")
  void decides(
      final String name,
      final Optional<GlobalPos> link,
      final List<BlockPos> cells,
      final BlockPos lever,
      final Optional<RefusalReason> expected) {
    assertEquals(expected, GateLeverPlacing.refusalFor(link, World.OVERWORLD, lever, cells, RANGE));
  }
}
