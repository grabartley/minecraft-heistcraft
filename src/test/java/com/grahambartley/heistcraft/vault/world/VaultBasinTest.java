package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultBasinTest {

  private static final int SEA = 31;
  private static final VaultBasin.Shape SHAPE = new VaultBasin.Shape(3, 0, 4, 8, 2);
  private static final BlockBox BODY = new BlockBox(0, 40, 0, 9, 60, 9);
  private static final BlockBox SHORE = new BlockBox(13, 40, 0, 18, 50, 9);
  private static final BlockState STONE = Blocks.NETHERRACK.getDefaultState();
  private static final BlockState LAVA = Blocks.LAVA.getDefaultState();
  private static final BlockState AIR = Blocks.AIR.getDefaultState();

  private static final VaultColumns OPEN_SEA = (x, y, z) -> y <= SEA ? LAVA : AIR;
  private static final VaultColumns ISLAND = (x, y, z) -> y <= 35 ? STONE : AIR;
  private static final VaultColumns CLIFF = (x, y, z) -> y <= 60 ? STONE : AIR;
  private static final VaultColumns SHOALS =
      (x, y, z) -> y <= SEA - 2 ? STONE : y <= SEA ? LAVA : AIR;

  private static VaultBasin basin() {
    return new VaultBasin(SEA, Blocks.LAVA, 42L, SHAPE, List.of(BODY), List.of(SHORE));
  }

  @Test
  @DisplayName("over open lava the basin runs its full depth and clears the headroom")
  void openSea() {
    final VaultBasin.Column column = basin().column(5, 5, OPEN_SEA);
    assertTrue(column.floor() >= SEA - SHAPE.depth() + 1 && column.floor() <= SEA - 1);
    assertEquals(SEA + SHAPE.headroom(), column.top());
    assertNull(column.bed());
  }

  @Test
  @DisplayName("an island is cut away and the rock under it becomes the basin's bed")
  void island() {
    final VaultBasin.Column column = basin().column(5, 5, ISLAND);
    assertTrue(column.open());
    assertEquals(STONE, column.bed());
  }

  @Test
  @DisplayName("rock that rises past the headroom stays whole")
  void cliff() {
    assertFalse(basin().column(5, 5, CLIFF).open());
  }

  @Test
  @DisplayName("the basin ends past its reach from the body")
  void reach() {
    assertTrue(basin().column(-3, 5, OPEN_SEA).open());
    assertFalse(basin().column(-4, 5, OPEN_SEA).open());
  }

  @Test
  @DisplayName("the basin keeps clear of the shore pieces")
  void shore() {
    assertTrue(basin().column(10, 5, OPEN_SEA).open());
    assertFalse(basin().column(11, 5, OPEN_SEA).open());
  }

  @Test
  @DisplayName("the lava gets shallower toward the edge")
  void shelves() {
    final VaultBasin basin = basin();
    assertTrue(basin.column(0, 5, SHOALS).floor() < basin.column(-2, 5, SHOALS).floor());
    assertEquals(SEA, basin.column(-3, 5, SHOALS).floor());
  }

  @Test
  @DisplayName("placing writes the bed, lava to sea level and air through the headroom")
  void placesTheColumn() {
    final Map<BlockPos, BlockState> written = place(ISLAND, new BlockBox(5, 0, 5, 5, 255, 5));
    final int floor = basin().column(5, 5, ISLAND).floor();
    assertEquals(STONE, written.get(new BlockPos(5, floor - 1, 5)));
    for (int y = floor; y <= SEA; y++) {
      assertEquals(LAVA, written.get(new BlockPos(5, y, 5)));
    }
    for (int y = SEA + 1; y <= SEA + SHAPE.headroom(); y++) {
      assertEquals(AIR, written.get(new BlockPos(5, y, 5)));
    }
    assertFalse(written.containsKey(new BlockPos(5, SEA + SHAPE.headroom() + 1, 5)));
    assertFalse(written.containsKey(new BlockPos(5, floor - 2, 5)));
  }

  @Test
  @DisplayName("rock beside new lava is laid back as the noise made it, so no cave can drain it")
  void banks() {
    final VaultBasin basin = basin();
    final Map<BlockPos, BlockState> written = place(ISLAND, new BlockBox(-4, 0, 5, -4, 255, 5));
    assertEquals(SEA, basin.column(-3, 5, ISLAND).floor());
    assertEquals(STONE, written.get(new BlockPos(-4, SEA, 5)));
    assertFalse(written.containsKey(new BlockPos(-4, SEA - 1, 5)));
    assertTrue(basin.holds(new BlockPos(-4, SEA, 5), ISLAND));
    assertFalse(basin.holds(new BlockPos(-4, SEA - 1, 5), ISLAND));
  }

  @Test
  @DisplayName("the basin holds exactly the cells it writes")
  void holdsWhatItWrites() {
    final VaultBasin basin = basin();
    final BlockBox area = new BlockBox(-6, 0, -6, 14, 255, 14);
    final Map<BlockPos, BlockState> written = place(ISLAND, area);
    BlockPos.stream(new BlockBox(-6, SEA - 6, -6, 14, SEA + 10, 14))
        .forEach(
            pos ->
                assertEquals(
                    written.containsKey(pos.toImmutable()),
                    basin.holds(pos, ISLAND),
                    "mismatch at " + pos));
  }

  @Test
  @DisplayName("a basin read back from its save plans the same columns")
  void roundTrips() {
    final VaultBasin basin =
        new VaultBasin(
            SEA,
            Blocks.LAVA,
            7L,
            new VaultBasin.Shape(3, 6, 4, 8, 2),
            List.of(BODY),
            List.of(SHORE));
    final NbtCompound nbt = new NbtCompound();
    basin.writeNbt(null, nbt);
    final BlockBox box = basin.getBoundingBox();
    nbt.putIntArray(
        "BB",
        new int[] {
          box.getMinX(), box.getMinY(), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ()
        });
    final VaultBasin read = new VaultBasin(null, nbt);
    assertEquals(box, read.getBoundingBox());
    for (int x = box.getMinX(); x <= box.getMaxX(); x++) {
      for (int z = box.getMinZ(); z <= box.getMaxZ(); z++) {
        assertEquals(basin.column(x, z, SHOALS), read.column(x, z, SHOALS), "at " + x + "," + z);
      }
    }
  }

  private static Map<BlockPos, BlockState> place(final VaultColumns terrain, final BlockBox area) {
    final Map<BlockPos, BlockState> written = new HashMap<>();
    basin().place(area, terrain, (pos, state) -> written.put(pos.toImmutable(), state));
    return written;
  }
}
