package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class BlockShapes {

  private static final double U = BlockShape.UNIT;
  private static final double SLAB = 8;
  private static final Set<String> NO_BODY =
      Set.of(
          "minecraft:air",
          "minecraft:water",
          "minecraft:lava",
          "minecraft:rail",
          "minecraft:powered_rail",
          "minecraft:detector_rail",
          "minecraft:activator_rail",
          "minecraft:sculk_vein",
          "minecraft:vine",
          "minecraft:torch",
          "minecraft:redstone_wire",
          "minecraft:fire",
          "heistcraft:vault_marker",
          "heistcraft:sealed_door_seed",
          "heistcraft:side_door_seed",
          "heistcraft:vault_bell_pull",
          "heistcraft:vault_bell_rope",
          "heistcraft:twin_keyhole",
          "minecraft:light_weighted_pressure_plate",
          "minecraft:heavy_weighted_pressure_plate",
          "minecraft:cobweb",
          "minecraft:tripwire",
          "minecraft:tripwire_hook");
  private static final Map<String, double[]> DECOR =
      Map.of(
          "heistcraft:ledger_stack", new double[] {2, 0, 3, 14, 7, 13},
          "heistcraft:coin_tray", new double[] {1, 0, 2, 15, 5, 14},
          "heistcraft:key_rack", new double[] {1, 3, 14, 15, 14, 16},
          "heistcraft:teller_grille", new double[] {0, 0, 7, U, U, 9});
  private static final Map<String, double[]> FIXED =
      Map.ofEntries(
          Map.entry("minecraft:dirt_path", new double[] {0, 0, 0, U, 15, U}),
          Map.entry("minecraft:campfire", new double[] {0, 0, 0, U, 7, U}),
          Map.entry("minecraft:soul_campfire", new double[] {0, 0, 0, U, 7, U}),
          Map.entry("minecraft:flower_pot", new double[] {5, 0, 5, 11, 6, 11}),
          Map.entry("minecraft:chest", new double[] {1, 0, 1, 15, 14, 15}),
          Map.entry("minecraft:stonecutter", new double[] {0, 0, 0, U, 9, U}),
          Map.entry("minecraft:sculk_sensor", new double[] {0, 0, 0, U, 8, U}),
          Map.entry("minecraft:sculk_shrieker", new double[] {0, 0, 0, U, 8, U}),
          Map.entry("heistcraft:fence_ledger", new double[] {0, 0, 0, U, 13, U}),
          Map.entry("minecraft:decorated_pot", new double[] {1, 0, 1, 15, U, 15}),
          Map.entry(
              "minecraft:brewing_stand", new double[] {1, 0, 1, 15, 2, 15, 7, 0, 7, 9, 14, 9}),
          Map.entry(
              "minecraft:hopper",
              new double[] {
                0, 10, 0, U, 11, U, 0, 11, 0, 2, U, U, 14, 11, 0, U, U, U, 2, 11, 0, 14, U, 2, 2,
                11, 14, 14, U, U, 4, 4, 4, 12, 10, 12, 6, 0, 6, 10, 4, 10
              }),
          Map.entry(
              "minecraft:lectern",
              new double[] {0, 0, 0, U, 2, U, 4, 2, 4, 12, 14, 12, 0, 15, 0, U, 15, U}),
          Map.entry(
              "minecraft:composter",
              new double[] {
                0, 0, 0, U, 2, U, 0, 2, 0, 2, U, U, 14, 2, 0, U, U, U, 2, 2, 0, 14, U, 2, 2, 2, 14,
                14, U, U
              }),
          Map.entry(
              "minecraft:cauldron",
              new double[] {
                0, 3, 0, U, 4, U, 0, 4, 0, 2, U, U, 14, 4, 0, U, U, U, 2, 4, 0, 14, U, 2, 2, 4, 14,
                14, U, U, 0, 0, 0, 4, 3, 2, 0, 0, 2, 2, 3, 4, 12, 0, 0, U, 3, 2, 14, 0, 2, U, 3, 4,
                0, 0, 14, 4, 3, U, 0, 0, 12, 2, 3, 14, 12, 0, 14, U, 3, U, 14, 0, 12, U, 3, 14
              }));

  private BlockShapes() {}

  static BlockShape of(final String block, final Map<String, String> properties) {
    if (NO_BODY.contains(block)
        || block.endsWith("_banner")
        || block.endsWith("_sign")
        || block.endsWith("_torch")) {
      return BlockShape.EMPTY;
    }
    if (block.equals("minecraft:lava_cauldron") || block.equals("minecraft:water_cauldron")) {
      return BlockShape.ofBoxes(FIXED.get("minecraft:cauldron"));
    }
    if (DECOR.containsKey(block)) {
      return decor(DECOR.get(block), properties.getOrDefault("facing", "north"));
    }
    if (FIXED.containsKey(block)) {
      return BlockShape.ofBoxes(FIXED.get(block));
    }
    if (block.equals("minecraft:cake")) {
      return cake(Integer.parseInt(properties.getOrDefault("bites", "0")));
    }
    if (block.endsWith("_bed")) {
      return bed(properties);
    }
    return byFamily(block, properties);
  }

  private static BlockShape decor(final double[] north, final String facing) {
    return BlockShape.ofBoxes(
        turned(facing, north[0], north[1], north[2], north[3], north[4], north[5]));
  }

  private static BlockShape cake(final int bites) {
    return BlockShape.ofBoxes(1 + 2 * bites, 0, 1, 15, 8, 15);
  }

  private static BlockShape bed(final Map<String, String> properties) {
    final boolean head = "head".equals(properties.get("part"));
    final String facing = properties.getOrDefault("facing", "north");
    final String legsAt = head ? facing : opposite(facing);
    final double[][] legs =
        switch (legsAt) {
          case "south" -> new double[][] {{0, 0, 13, 3, 3, U}, {13, 0, 13, U, 3, U}};
          case "east" -> new double[][] {{13, 0, 0, U, 3, 3}, {13, 0, 13, U, 3, U}};
          case "west" -> new double[][] {{0, 0, 0, 3, 3, 3}, {0, 0, 13, 3, 3, U}};
          default -> new double[][] {{0, 0, 0, 3, 3, 3}, {13, 0, 0, U, 3, 3}};
        };
    final double[] edges = new double[18];
    System.arraycopy(new double[] {0, 3, 0, U, 9, U}, 0, edges, 0, 6);
    System.arraycopy(legs[0], 0, edges, 6, 6);
    System.arraycopy(legs[1], 0, edges, 12, 6);
    return BlockShape.ofBoxes(edges);
  }

  private static String opposite(final String facing) {
    return switch (facing) {
      case "north" -> "south";
      case "south" -> "north";
      case "east" -> "west";
      default -> "east";
    };
  }

  private static BlockShape byFamily(final String block, final Map<String, String> properties) {
    if (block.endsWith("_slab")) {
      return slab(properties.getOrDefault("type", "bottom"));
    }
    if (block.endsWith("_stairs")) {
      return stairs(properties);
    }
    if (block.endsWith("_trapdoor")) {
      return trapdoor(properties);
    }
    if (block.endsWith("_door")) {
      return door(properties);
    }
    if (block.endsWith("_fence_gate")) {
      return fenceGate(properties);
    }
    if (block.endsWith("_fence")) {
      return connecting(properties, 6, 6, 24);
    }
    if (block.endsWith("_wall")) {
      return wall(properties);
    }
    if (block.endsWith("_pane") || block.equals("minecraft:iron_bars")) {
      return connecting(properties, 7, 7, U);
    }
    if (block.endsWith("_carpet")) {
      return BlockShape.ofBoxes(0, 0, 0, U, 1, U);
    }
    return special(block, properties);
  }

  private static BlockShape special(final String block, final Map<String, String> properties) {
    return switch (block) {
      case "minecraft:ladder" -> onSide(properties.getOrDefault("facing", "north"));
      case "minecraft:lantern", "minecraft:soul_lantern" ->
          lantern("true".equals(properties.get("hanging")));
      case "minecraft:chain" -> chain(properties.getOrDefault("axis", "y"));
      case "minecraft:bell" -> bell(properties.getOrDefault("attachment", "ceiling"));
      case "minecraft:anvil" -> anvil(properties.getOrDefault("facing", "north"));
      case "minecraft:lightning_rod" -> BlockShape.ofBoxes(6, 0, 6, 10, U, 10);
      case "minecraft:candle" -> candle(properties.getOrDefault("candles", "1"));
      case "minecraft:snow" ->
          BlockShape.ofBoxes(
              0, 0, 0, U, (Integer.parseInt(properties.getOrDefault("layers", "1")) - 1) * 2.0, U);
      case "heistcraft:vault_shutter" -> shutter(properties);
      case "heistcraft:deposit_box" ->
          BlockShape.ofBoxes(
              0.25, 0, 0.25, 15.75, "top".equals(properties.get("kind")) ? 12.6 : 11.25, 15.75);
      case "heistcraft:locksmith_bench" -> bench(properties.getOrDefault("facing", "north"));
      default -> BlockShape.FULL;
    };
  }

  private static BlockShape bench(final String facing) {
    return flat(
        List.of(
            new double[] {0, 0, 0, U, 12, U},
            turned(facing, 1, 12, 13, 15, U, U),
            turned(facing, 9, 12, 1, 15, 15, 8)));
  }

  private static double[] turned(
      final String facing,
      final double west,
      final double bottom,
      final double north,
      final double east,
      final double top,
      final double south) {
    return switch (facing) {
      case "east" -> new double[] {U - south, bottom, west, U - north, top, east};
      case "south" -> new double[] {U - east, bottom, U - south, U - west, top, U - north};
      case "west" -> new double[] {north, bottom, U - east, south, top, U - west};
      default -> new double[] {west, bottom, north, east, top, south};
    };
  }

  private static BlockShape shutter(final Map<String, String> properties) {
    if (!"true".equals(properties.get("lowered"))) {
      return BlockShape.EMPTY;
    }
    final String facing = properties.getOrDefault("facing", "north");
    return facing.equals("east") || facing.equals("west")
        ? BlockShape.ofBoxes(6.5, 0, 0, 9.5, U, U)
        : BlockShape.ofBoxes(0, 0, 6.5, U, U, 9.5);
  }

  private static BlockShape slab(final String type) {
    return switch (type) {
      case "top" -> BlockShape.ofBoxes(0, SLAB, 0, U, U, U);
      case "double" -> BlockShape.FULL;
      default -> BlockShape.ofBoxes(0, 0, 0, U, SLAB, U);
    };
  }

  private static BlockShape stairs(final Map<String, String> properties) {
    final String facing = properties.getOrDefault("facing", "north");
    final boolean top = "top".equals(properties.get("half"));
    final String left = Compass.turned(facing, -1);
    final String right = Compass.turned(facing, 1);
    final String back = Compass.opposite(facing);
    final List<String[]> quarters = new ArrayList<>();
    switch (properties.getOrDefault("shape", "straight")) {
      case "outer_left" -> quarters.add(new String[] {facing, left});
      case "outer_right" -> quarters.add(new String[] {facing, right});
      case "inner_left" -> {
        quarters.add(new String[] {facing, left});
        quarters.add(new String[] {facing, right});
        quarters.add(new String[] {back, left});
      }
      case "inner_right" -> {
        quarters.add(new String[] {facing, left});
        quarters.add(new String[] {facing, right});
        quarters.add(new String[] {back, right});
      }
      default -> {
        quarters.add(new String[] {facing, left});
        quarters.add(new String[] {facing, right});
      }
    }
    final double[] edges = new double[(quarters.size() + 1) * 6];
    final double[] half =
        top ? new double[] {0, SLAB, 0, U, U, U} : new double[] {0, 0, 0, U, SLAB, U};
    System.arraycopy(half, 0, edges, 0, half.length);
    final double low = top ? 0 : SLAB;
    final double high = top ? SLAB : U;
    int at = half.length;
    for (final String[] quarter : quarters) {
      final boolean east = quarter[0].equals("east") || quarter[1].equals("east");
      final boolean south = quarter[0].equals("south") || quarter[1].equals("south");
      edges[at] = east ? SLAB : 0;
      edges[at + 1] = low;
      edges[at + 2] = south ? SLAB : 0;
      edges[at + 3] = east ? U : SLAB;
      edges[at + 4] = high;
      edges[at + 5] = south ? U : SLAB;
      at += 6;
    }
    return BlockShape.ofBoxes(edges);
  }

  private static BlockShape door(final Map<String, String> properties) {
    final String facing = properties.getOrDefault("facing", "north");
    if (!"true".equals(properties.get("open"))) {
      return onSide(facing);
    }
    final boolean right = "right".equals(properties.get("hinge"));
    return onSide(Compass.turned(facing, right ? -1 : 1));
  }

  private static BlockShape onSide(final String facing) {
    return switch (facing) {
      case "north" -> BlockShape.ofBoxes(0, 0, 13, U, U, U);
      case "south" -> BlockShape.ofBoxes(0, 0, 0, U, U, 3);
      case "west" -> BlockShape.ofBoxes(13, 0, 0, U, U, U);
      default -> BlockShape.ofBoxes(0, 0, 0, 3, U, U);
    };
  }

  private static BlockShape trapdoor(final Map<String, String> properties) {
    if ("true".equals(properties.get("open"))) {
      return onSide(properties.getOrDefault("facing", "north"));
    }
    return "top".equals(properties.get("half"))
        ? BlockShape.ofBoxes(0, 13, 0, U, U, U)
        : BlockShape.ofBoxes(0, 0, 0, U, 3, U);
  }

  private static BlockShape fenceGate(final Map<String, String> properties) {
    if ("true".equals(properties.get("open"))) {
      return BlockShape.EMPTY;
    }
    final String facing = properties.getOrDefault("facing", "north");
    return facing.equals("east") || facing.equals("west")
        ? BlockShape.ofBoxes(6, 0, 0, 10, 24, U)
        : BlockShape.ofBoxes(0, 0, 6, U, 24, 10);
  }

  private static BlockShape connecting(
      final Map<String, String> properties,
      final double post,
      final double arm,
      final double height) {
    final List<double[]> boxes = new ArrayList<>();
    boxes.add(new double[] {post, 0, post, U - post, height, U - post});
    addArms(properties, arm, height, boxes);
    return flat(boxes);
  }

  private static void addArms(
      final Map<String, String> properties,
      final double arm,
      final double height,
      final List<double[]> boxes) {
    if (connected(properties, "north")) {
      boxes.add(new double[] {arm, 0, 0, U - arm, height, SLAB});
    }
    if (connected(properties, "south")) {
      boxes.add(new double[] {arm, 0, SLAB, U - arm, height, U});
    }
    if (connected(properties, "west")) {
      boxes.add(new double[] {0, 0, arm, SLAB, height, U - arm});
    }
    if (connected(properties, "east")) {
      boxes.add(new double[] {SLAB, 0, arm, U, height, U - arm});
    }
  }

  private static boolean connected(final Map<String, String> properties, final String side) {
    final String value = properties.getOrDefault(side, "false");
    return !value.equals("false") && !value.equals("none");
  }

  private static BlockShape wall(final Map<String, String> properties) {
    final List<double[]> boxes = new ArrayList<>();
    if (!"false".equals(properties.get("up"))) {
      boxes.add(new double[] {4, 0, 4, 12, 24, 12});
    }
    addArms(properties, 5, 24, boxes);
    return flat(boxes);
  }

  private static BlockShape flat(final List<double[]> boxes) {
    final double[] edges = new double[boxes.size() * 6];
    for (int index = 0; index < boxes.size(); index++) {
      System.arraycopy(boxes.get(index), 0, edges, index * 6, 6);
    }
    return BlockShape.ofBoxes(edges);
  }

  private static BlockShape lantern(final boolean hanging) {
    return hanging
        ? BlockShape.ofBoxes(5, 1, 5, 11, 8, 11, 6, 8, 6, 10, 10, 10)
        : BlockShape.ofBoxes(5, 0, 5, 11, 7, 11, 6, 7, 6, 10, 9, 10);
  }

  private static BlockShape chain(final String axis) {
    return switch (axis) {
      case "x" -> BlockShape.ofBoxes(0, 6.5, 6.5, U, 9.5, 9.5);
      case "z" -> BlockShape.ofBoxes(6.5, 6.5, 0, 9.5, 9.5, U);
      default -> BlockShape.ofBoxes(6.5, 0, 6.5, 9.5, U, 9.5);
    };
  }

  private static BlockShape bell(final String attachment) {
    return attachment.equals("floor")
        ? BlockShape.FULL
        : BlockShape.ofBoxes(5, 6, 5, 11, 13, 11, 4, 4, 4, 12, 6, 12, 7, 13, 7, 9, U, 9);
  }

  private static BlockShape anvil(final String facing) {
    return facing.equals("east") || facing.equals("west")
        ? BlockShape.ofBoxes(
            2, 0, 2, 14, 4, 14, 3, 4, 4, 13, 5, 12, 4, 5, 6, 12, 10, 10, 0, 10, 3, U, U, 13)
        : BlockShape.ofBoxes(
            2, 0, 2, 14, 4, 14, 4, 4, 3, 12, 5, 13, 6, 5, 4, 10, 10, 12, 3, 10, 0, 13, U, U);
  }

  private static BlockShape candle(final String count) {
    return switch (count) {
      case "2" -> BlockShape.ofBoxes(5, 0, 6, 11, 6, 9);
      case "3" -> BlockShape.ofBoxes(5, 0, 6, 10, 6, 11);
      case "4" -> BlockShape.ofBoxes(5, 0, 5, 11, 6, 10);
      default -> BlockShape.ofBoxes(7, 0, 7, 9, 6, 9);
    };
  }
}
