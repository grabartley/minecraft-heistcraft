package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultBasinTest {

  private static final int SEA = 31;
  private static final BlockBox BODY = new BlockBox(0, 40, 0, 9, 60, 9);
  private static final BlockBox SHORE = new BlockBox(13, 40, 0, 18, 50, 9);
  private static final BlockState STONE = Blocks.NETHERRACK.getDefaultState();
  private static final BlockState LAVA = Blocks.LAVA.getDefaultState();
  private static final BlockState AIR = Blocks.AIR.getDefaultState();
  private static final VaultColumns SHOALS =
      (x, y, z) -> y <= SEA - 2 ? STONE : y <= SEA ? LAVA : AIR;

  private static VaultBasin basin() {
    return new VaultBasin(
        new VaultBasinPlan(
            SEA,
            Blocks.LAVA,
            7L,
            new VaultBasinPlan.Shape(3, 6, 4, 8, 2),
            List.of(BODY),
            List.of(SHORE)));
  }

  @Test
  @DisplayName("a basin read back from its save holds the same cells")
  void roundTrips() {
    final VaultBasin basin = basin();
    final NbtCompound nbt = new NbtCompound();
    basin.writeNbt(null, nbt);
    final VaultBasin read = new VaultBasin(null, nbt);
    final BlockBox box = basin.getBoundingBox();
    assertEquals(box, read.getBoundingBox());
    final Predicate<BlockPos> held = basin.cells(SHOALS);
    final Predicate<BlockPos> readHeld = read.cells(SHOALS);
    BlockPos.stream(box)
        .forEach(pos -> assertEquals(held.test(pos), readHeld.test(pos), "at " + pos));
  }

  @Test
  @DisplayName("the built bounds leave the basin out")
  void builtBoundsSkipTheBasin() {
    final VaultSteps steps =
        new VaultSteps(List.of(new VaultStepPlan.Step(new BlockPos(4, 70, 8), Direction.EAST, 66)));
    final List<StructurePiece> pieces = List.of(basin(), steps);
    assertEquals(Optional.of(steps.getBoundingBox()), VaultBasin.builtBounds(pieces));
  }
}
