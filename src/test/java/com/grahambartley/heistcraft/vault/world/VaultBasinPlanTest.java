package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultBasinPlanTest {

  private static final int SEA = 31;
  private static final VaultBasinPlan.Shape SHAPE = new VaultBasinPlan.Shape(3, 0, 4, 8, 2);
  private static final int TOP = SEA + SHAPE.headroom();
  private static final BlockBox BODY = new BlockBox(0, 40, 0, 9, 60, 9);
  private static final BlockBox SHORE = new BlockBox(13, 40, 0, 18, 50, 9);
  private static final BlockBox ALL = new BlockBox(-6, 0, -6, 14, 255, 14);
  private static final BlockState STONE = Blocks.NETHERRACK.getDefaultState();
  private static final BlockState SOUL_SOIL = Blocks.SOUL_SOIL.getDefaultState();
  private static final BlockState BASALT = Blocks.BASALT.getDefaultState();
  private static final BlockState LAVA = Blocks.LAVA.getDefaultState();
  private static final BlockState AIR = Blocks.AIR.getDefaultState();

  private static final VaultColumns OPEN_SEA = (x, y, z) -> y <= SEA ? LAVA : AIR;
  private static final VaultColumns ISLAND = (x, y, z) -> y <= 35 ? STONE : AIR;
  private static final VaultColumns CLIFF = (x, y, z) -> y <= 60 ? STONE : AIR;
  private static final VaultColumns SHOALS =
      (x, y, z) -> y <= SEA - 2 ? STONE : y <= SEA ? LAVA : AIR;
  private static final VaultColumns EMPTY = (x, y, z) -> AIR;

  private static VaultBasinPlan basin() {
    return new VaultBasinPlan(SEA, Blocks.LAVA, 42L, SHAPE, List.of(BODY), List.of(SHORE));
  }

  private static VaultBasinPlan.Column column(
      final int x, final int z, final VaultColumns terrain) {
    return basin().planner(terrain).column(x, z);
  }

  @Test
  @DisplayName("over open lava the basin runs its full depth and clears the headroom")
  void openSea() {
    final VaultBasinPlan.Column column = column(5, 5, OPEN_SEA);
    assertTrue(column.floor() >= SEA - SHAPE.depth() + 1 && column.floor() <= SEA - 1);
    assertEquals(TOP, column.top());
    assertFalse(column.sealed());
  }

  @Test
  @DisplayName("an island is cut away and the rock under it becomes the basin's bed")
  void island() {
    final VaultBasinPlan.Column column = column(5, 5, ISLAND);
    assertTrue(column.open());
    assertTrue(column.sealed());
  }

  @Test
  @DisplayName("rock that reaches the top of the headroom stays whole")
  void cliff() {
    assertFalse(column(5, 5, CLIFF).open());
    final VaultColumns ledge = (x, y, z) -> y <= SEA || y == TOP ? STONE : AIR;
    assertFalse(column(5, 5, ledge).open());
  }

  @Test
  @DisplayName("the basin ends past its reach from the body")
  void reach() {
    assertTrue(column(-3, 5, OPEN_SEA).open());
    assertFalse(column(-4, 5, OPEN_SEA).open());
  }

  @Test
  @DisplayName("the basin keeps clear of the shore pieces")
  void shore() {
    assertTrue(column(10, 5, OPEN_SEA).open());
    assertFalse(column(11, 5, OPEN_SEA).open());
  }

  @Test
  @DisplayName("the lava gets shallower toward the edge")
  void shelves() {
    final VaultBasinPlan.Planner planner = basin().planner(SHOALS);
    assertTrue(planner.column(0, 5).floor() < planner.column(-2, 5).floor());
    assertEquals(SEA, planner.column(-3, 5).floor());
  }

  @Test
  @DisplayName("placing lays lava to sea level and air through the headroom, and keeps the bed")
  void placesTheColumn() {
    final Map<BlockPos, BlockState> written =
        place(ISLAND, ISLAND, new BlockBox(5, 0, 5, 5, 255, 5));
    final int floor = column(5, 5, ISLAND).floor();
    for (int y = floor; y <= SEA; y++) {
      assertEquals(LAVA, written.get(new BlockPos(5, y, 5)));
    }
    for (int y = SEA + 1; y <= TOP; y++) {
      assertEquals(AIR, written.get(new BlockPos(5, y, 5)));
    }
    assertFalse(written.containsKey(new BlockPos(5, floor - 1, 5)), "A sound bed is left alone");
    assertFalse(written.containsKey(new BlockPos(5, TOP + 1, 5)));
  }

  @Test
  @DisplayName("a hole in the bed is filled from the real ground beside it, not from the noise")
  void patchesTheBed() {
    final int floor = column(5, 5, ISLAND).floor();
    final BlockPos bed = new BlockPos(5, floor - 1, 5);
    final VaultColumns placed =
        (x, y, z) -> x == 5 && z == 5 && y == bed.getY() ? AIR : y <= 35 ? SOUL_SOIL : AIR;
    final Map<BlockPos, BlockState> written =
        place(ISLAND, placed, new BlockBox(5, 0, 5, 5, 255, 5));
    assertEquals(SOUL_SOIL, written.get(bed));
  }

  @Test
  @DisplayName("blocks a feature stacked on the cleared rock are cleared with it")
  void clearsWhatRestedOnTheHeadroom() {
    final VaultColumns placed =
        (x, y, z) -> y <= 35 ? STONE : x == 5 && z == 5 && y <= TOP + 3 ? BASALT : AIR;
    final Map<BlockPos, BlockState> written =
        place(ISLAND, placed, new BlockBox(5, 0, 5, 5, 255, 5));
    for (int y = TOP + 1; y <= TOP + 3; y++) {
      assertEquals(AIR, written.get(new BlockPos(5, y, 5)), "at " + y);
    }
    assertFalse(written.containsKey(new BlockPos(5, TOP + 4, 5)));
  }

  @Test
  @DisplayName("the basin clears and holds the open air above it up to the rock overhead")
  void holdsTheAirUpToTheRock() {
    final VaultColumns roofed = (x, y, z) -> y <= 35 || y >= TOP + 5 ? STONE : AIR;
    final VaultColumns placed =
        (x, y, z) -> y <= 35 || y >= TOP + 5 ? STONE : y == TOP + 4 ? BASALT : AIR;
    final VaultBasinPlan basin = basin();
    assertEquals(TOP + 4, basin.planner(roofed).column(5, 5).ceiling());
    final Predicate<BlockPos> held = basin.cells(roofed);
    assertTrue(held.test(new BlockPos(5, TOP + 4, 5)));
    assertFalse(held.test(new BlockPos(5, TOP + 5, 5)));
    final Map<BlockPos, BlockState> written = new HashMap<>();
    basin.place(
        new BlockBox(5, 0, 5, 5, 255, 5),
        roofed,
        placed,
        (pos, state) -> written.put(pos.toImmutable(), state));
    assertEquals(AIR, written.get(new BlockPos(5, TOP + 4, 5)));
    assertFalse(written.containsKey(new BlockPos(5, TOP + 5, 5)));
  }

  @Test
  @DisplayName("sound rock beside new lava is left as it is, and a cave beside it is filled")
  void banks() {
    final Predicate<BlockPos> held = basin().cells(ISLAND);
    assertEquals(SEA, column(-3, 5, ISLAND).floor());
    assertTrue(held.test(new BlockPos(-4, SEA, 5)));
    assertFalse(held.test(new BlockPos(-4, SEA - 1, 5)));
    final BlockBox bank = new BlockBox(-4, 0, 5, -4, 255, 5);
    assertFalse(place(ISLAND, ISLAND, bank).containsKey(new BlockPos(-4, SEA, 5)));
    final VaultColumns cave =
        (x, y, z) -> x == -4 && z == 5 && y == SEA ? AIR : y <= 35 ? SOUL_SOIL : AIR;
    assertEquals(SOUL_SOIL, place(ISLAND, cave, bank).get(new BlockPos(-4, SEA, 5)));
  }

  @Test
  @DisplayName("over open ground the basin writes exactly the cells it holds through the headroom")
  void holdsWhatItWrites() {
    final Predicate<BlockPos> held = basin().cells(ISLAND);
    final Map<BlockPos, BlockState> written = place(ISLAND, EMPTY, ALL);
    BlockPos.stream(new BlockBox(-6, SEA - 6, -6, 14, TOP, 14))
        .forEach(
            pos ->
                assertEquals(
                    written.containsKey(pos.toImmutable()), held.test(pos), "mismatch at " + pos));
  }

  @Test
  @DisplayName("the basin never writes a cell it does not hold")
  void writesOnlyHeldCells() {
    final Predicate<BlockPos> held = basin().cells(ISLAND);
    final VaultColumns cluttered = (x, y, z) -> y <= 35 ? STONE : y <= TOP + 6 ? BASALT : AIR;
    place(ISLAND, cluttered, ALL)
        .keySet()
        .forEach(pos -> assertTrue(held.test(pos), "wrote unheld " + pos));
  }

  private static Map<BlockPos, BlockState> place(
      final VaultColumns terrain, final VaultColumns placed, final BlockBox area) {
    final Map<BlockPos, BlockState> written = new HashMap<>();
    basin().place(area, terrain, placed, (pos, state) -> written.put(pos.toImmutable(), state));
    return written;
  }
}
