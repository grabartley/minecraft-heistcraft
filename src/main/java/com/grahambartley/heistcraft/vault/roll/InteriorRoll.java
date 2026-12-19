package com.grahambartley.heistcraft.vault.roll;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.stream.IntStream;
import net.minecraft.util.math.BlockPos;

public final class InteriorRoll {

  public static final int BOX_SPREAD = 2;
  public static final int FEWEST_BOXES = 2;
  public static final int POSTS_FILLED_PERCENT = 60;
  private static final int PERCENT = 100;
  private static final long RUN_SALT = 0x9E3779B97F4A7C15L;
  private static final long START_SALT = 0xC2B2AE3D27D4EB4FL;

  private InteriorRoll() {}

  private record Spot(int socket, BlockPos pos) {}

  public static long seed(final long worldSeed, final long start, final int run) {
    return mix(worldSeed ^ mix(start ^ START_SALT) ^ mix(run * RUN_SALT));
  }

  public static List<RoomPick> roll(final InteriorPlan plan, final long seed) {
    final SplittableRandom random = new SplittableRandom(seed);
    final List<InteriorSocket> sockets = plan.sockets();
    final int[] variants = variants(sockets, random);
    final List<Set<BlockPos>> cleared = new ArrayList<>();
    sockets.forEach(socket -> cleared.add(new HashSet<>()));
    boxes(plan, variants, random, cleared);
    posts(sockets, variants, random, cleared);
    routes(sockets, variants, random, cleared);
    return IntStream.range(0, sockets.size())
        .mapToObj(index -> new RoomPick(variants[index], sorted(cleared.get(index))))
        .toList();
  }

  public static int postsFilled(final int posts) {
    return (posts * POSTS_FILLED_PERCENT + PERCENT - 1) / PERCENT;
  }

  public static int boxesWanted(final int today, final SplittableRandom random) {
    final int fewest = Math.max(FEWEST_BOXES, today - BOX_SPREAD);
    final int most = Math.max(fewest, today + BOX_SPREAD);
    return fewest + random.nextInt(most - fewest + 1);
  }

  private static int[] variants(final List<InteriorSocket> sockets, final SplittableRandom random) {
    final int[] variants = new int[sockets.size()];
    final Map<String, List<Integer>> vaultPlaces = new TreeMap<>();
    for (int index = 0; index < sockets.size(); index++) {
      if (sockets.get(index).holdsVaultRoom()) {
        vaultPlaces
            .computeIfAbsent(sockets.get(index).group(), group -> new ArrayList<>())
            .add(index);
      }
    }
    final Set<Integer> vaultRooms = new HashSet<>();
    vaultPlaces
        .values()
        .forEach(places -> vaultRooms.add(places.get(random.nextInt(places.size()))));
    for (int index = 0; index < sockets.size(); index++) {
      final List<Integer> choices = sockets.get(index).variantsWhere(vaultRooms.contains(index));
      if (choices.isEmpty()) {
        throw new IllegalStateException(
            sockets.get(index).pool() + " has no room for this roll to place");
      }
      variants[index] = choices.get(random.nextInt(choices.size()));
    }
    return variants;
  }

  private static void boxes(
      final InteriorPlan plan,
      final int[] variants,
      final SplittableRandom random,
      final List<Set<BlockPos>> cleared) {
    final List<Spot> spots = new ArrayList<>();
    int fixed = 0;
    for (int index = 0; index < variants.length; index++) {
      final RoomSpots room = spotsOf(plan.sockets(), variants, index);
      fixed += room.fixedBoxes();
      for (final BlockPos box : room.boxes()) {
        spots.add(new Spot(index, box));
      }
    }
    final int wanted = boxesWanted(plan.boxes(), random) - fixed;
    clearAllBut(spots, Math.clamp(wanted, 0, spots.size()), random, cleared);
  }

  private static void posts(
      final List<InteriorSocket> sockets,
      final int[] variants,
      final SplittableRandom random,
      final List<Set<BlockPos>> cleared) {
    final List<Spot> spots = new ArrayList<>();
    for (int index = 0; index < variants.length; index++) {
      for (final BlockPos post : spotsOf(sockets, variants, index).posts()) {
        spots.add(new Spot(index, post));
      }
    }
    clearAllBut(spots, postsFilled(spots.size()), random, cleared);
  }

  private static void routes(
      final List<InteriorSocket> sockets,
      final int[] variants,
      final SplittableRandom random,
      final List<Set<BlockPos>> cleared) {
    for (int index = 0; index < variants.length; index++) {
      for (final Map<Integer, List<BlockPos>> routes :
          spotsOf(sockets, variants, index).patrols().values()) {
        final List<Integer> keys = List.copyOf(routes.keySet());
        final int kept = keys.get(random.nextInt(keys.size()));
        for (final int route : keys) {
          if (route != kept) {
            cleared.get(index).addAll(routes.get(route));
          }
        }
      }
    }
  }

  private static void clearAllBut(
      final List<Spot> spots,
      final int kept,
      final SplittableRandom random,
      final List<Set<BlockPos>> cleared) {
    final List<Spot> order = new ArrayList<>(spots);
    for (int index = order.size() - 1; index > 0; index--) {
      final int swap = random.nextInt(index + 1);
      final Spot held = order.get(index);
      order.set(index, order.get(swap));
      order.set(swap, held);
    }
    for (final Spot spot : order.subList(kept, order.size())) {
      cleared.get(spot.socket()).add(spot.pos());
    }
  }

  private static RoomSpots spotsOf(
      final List<InteriorSocket> sockets, final int[] variants, final int index) {
    return sockets.get(index).variants().get(variants[index]).spots();
  }

  private static List<BlockPos> sorted(final Set<BlockPos> positions) {
    return positions.stream().sorted(RoomSpots.STABLE).toList();
  }

  private static long mix(final long value) {
    long z = value;
    z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
    z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
    return z ^ (z >>> 31);
  }
}
