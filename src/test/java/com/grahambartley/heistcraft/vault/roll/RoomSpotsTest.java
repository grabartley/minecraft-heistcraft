package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoomSpotsTest {

  private static final int PATROLS = 16;

  private static SpotBlock box(final int x, final int y, final int z, final String kind) {
    return new SpotBlock(new BlockPos(x, y, z), RoomSpots.DEPOSIT_BOX, Map.of("kind", kind));
  }

  private static SpotBlock marker(final int x, final int z, final Map<String, String> properties) {
    return new SpotBlock(new BlockPos(x, 2, z), RoomSpots.MARKER, properties);
  }

  @Test
  @DisplayName("ordinary boxes are spots and the top and bonus boxes always stay")
  void boxes() {
    final RoomSpots spots =
        RoomSpots.of(
            List.of(
                box(5, 2, 1, "ordinary"),
                box(1, 2, 1, "ordinary"),
                box(3, 2, 1, "top"),
                box(4, 2, 1, "bonus"),
                box(6, 2, 1, "locker"),
                new SpotBlock(new BlockPos(2, 2, 1), RoomSpots.DEPOSIT_BOX, Map.of())));

    assertEquals(
        List.of(new BlockPos(1, 2, 1), new BlockPos(2, 2, 1), new BlockPos(5, 2, 1)),
        spots.boxes());
    assertEquals(2, spots.fixedBoxes());
  }

  @Test
  @DisplayName("every kind of guard post is a post spot")
  void posts() {
    final RoomSpots spots =
        RoomSpots.of(
            List.of(
                marker(4, 1, Map.of("kind", "turnkey_post")),
                marker(2, 1, Map.of("kind", "clerk_post")),
                marker(3, 1, Map.of("kind", "entrance"))));

    assertEquals(List.of(new BlockPos(2, 2, 1), new BlockPos(4, 2, 1)), spots.posts());
  }

  @Test
  @DisplayName("route markers group by patrol and then by route")
  void patrols() {
    final RoomSpots spots =
        RoomSpots.of(
            List.of(
                marker(9, 1, Map.of("kind", "route", "patrol", "0", "route", "1")),
                marker(1, 1, Map.of("kind", "route", "patrol", "0", "route", "0")),
                marker(5, 1, Map.of("kind", "route", "patrol", "0", "route", "0")),
                marker(2, 1, Map.of("kind", "route", "patrol", "1", "route", "0")),
                marker(3, 1, Map.of("kind", "route"))));

    assertEquals(
        Map.of(
            0,
            Map.of(
                0,
                List.of(new BlockPos(1, 2, 1), new BlockPos(3, 2, 1), new BlockPos(5, 2, 1)),
                1,
                List.of(new BlockPos(9, 2, 1))),
            1,
            Map.of(0, List.of(new BlockPos(2, 2, 1)))),
        spots.patrols());
  }

  @Test
  @DisplayName("patrols and their routes keep number order however they were given")
  void patrolOrder() {
    final Map<Integer, Map<Integer, List<BlockPos>>> given = new LinkedHashMap<>();
    for (int patrol = PATROLS - 1; patrol >= 0; patrol--) {
      final Map<Integer, List<BlockPos>> routes = new LinkedHashMap<>();
      for (int route = PATROLS - 1; route >= 0; route--) {
        routes.put(route, List.of(new BlockPos(patrol, 2, route)));
      }
      given.put(patrol, routes);
    }

    final RoomSpots spots = new RoomSpots(List.of(), 0, List.of(), given);

    final List<Integer> numbers = IntStream.range(0, PATROLS).boxed().toList();
    assertEquals(numbers, List.copyOf(spots.patrols().keySet()));
    spots.patrols().values().forEach(routes -> assertEquals(numbers, List.copyOf(routes.keySet())));
  }

  @Test
  @DisplayName("other blocks hold no spots")
  void none() {
    assertEquals(
        RoomSpots.NONE,
        RoomSpots.of(List.of(new SpotBlock(BlockPos.ORIGIN, "minecraft:stone", Map.of()))));
  }
}
