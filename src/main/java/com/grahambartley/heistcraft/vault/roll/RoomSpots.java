package com.grahambartley.heistcraft.vault.roll;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.util.math.BlockPos;

public record RoomSpots(
    List<BlockPos> boxes,
    int fixedBoxes,
    List<BlockPos> posts,
    Map<Integer, Map<Integer, List<BlockPos>>> patrols) {

  public static final String DEPOSIT_BOX = "heistcraft:deposit_box";
  public static final String MARKER = "heistcraft:vault_marker";
  public static final String ROUTE = "route";
  public static final String PATROL = "patrol";
  private static final String POST_SUFFIX = "_post";
  private static final String KIND = "kind";
  private static final String ORDINARY = "ordinary";
  private static final List<String> FIXED_BOXES = List.of("top", "bonus");
  public static final Comparator<BlockPos> STABLE =
      Comparator.comparingInt(BlockPos::getY)
          .thenComparingInt(BlockPos::getX)
          .thenComparingInt(BlockPos::getZ);

  public static final RoomSpots NONE = new RoomSpots(List.of(), 0, List.of(), Map.of());

  public RoomSpots {
    boxes = List.copyOf(boxes);
    posts = List.copyOf(posts);
    final TreeMap<Integer, Map<Integer, List<BlockPos>>> ordered = new TreeMap<>();
    patrols.forEach(
        (patrol, routes) ->
            ordered.put(patrol, Collections.unmodifiableSortedMap(new TreeMap<>(routes))));
    patrols = Collections.unmodifiableSortedMap(ordered);
  }

  public static RoomSpots of(final List<SpotBlock> blocks) {
    final List<BlockPos> boxes = new ArrayList<>();
    final List<BlockPos> posts = new ArrayList<>();
    final Map<Integer, Map<Integer, List<BlockPos>>> patrols = new TreeMap<>();
    int fixed = 0;
    for (final SpotBlock block : blocks) {
      if (block.block().equals(DEPOSIT_BOX)) {
        final String kind = block.property(KIND);
        if (kind.isEmpty() || kind.equals(ORDINARY)) {
          boxes.add(block.pos());
        } else if (FIXED_BOXES.contains(kind)) {
          fixed++;
        }
      } else if (block.block().equals(MARKER)) {
        final String kind = block.property(KIND);
        if (kind.endsWith(POST_SUFFIX)) {
          posts.add(block.pos());
        } else if (kind.equals(ROUTE)) {
          patrols
              .computeIfAbsent(number(block.property(PATROL)), patrol -> new TreeMap<>())
              .computeIfAbsent(number(block.property(ROUTE)), route -> new ArrayList<>())
              .add(block.pos());
        }
      }
    }
    boxes.sort(STABLE);
    posts.sort(STABLE);
    final Map<Integer, Map<Integer, List<BlockPos>>> sorted = new TreeMap<>();
    patrols.forEach(
        (patrol, routes) -> {
          final Map<Integer, List<BlockPos>> each = new TreeMap<>();
          routes.forEach(
              (route, points) -> each.put(route, points.stream().sorted(STABLE).toList()));
          sorted.put(patrol, each);
        });
    return new RoomSpots(boxes, fixed, posts, sorted);
  }

  private static int number(final String value) {
    return value.isEmpty() ? 0 : Integer.parseInt(value);
  }
}
