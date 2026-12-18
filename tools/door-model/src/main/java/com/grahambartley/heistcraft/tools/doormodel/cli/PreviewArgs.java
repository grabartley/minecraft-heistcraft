package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.compose.DyedLeaves;
import com.grahambartley.heistcraft.tools.doormodel.preview.DoorLineup;
import com.grahambartley.heistcraft.tools.doormodel.preview.ModelSwap;
import com.grahambartley.heistcraft.tools.doormodel.preview.Opening;
import com.grahambartley.heistcraft.tools.doormodel.preview.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class PreviewArgs {

  private static final String STAINED_GLASS_DOOR = "stained_glass_door";

  private PreviewArgs() {}

  static List<Size> sizes(final Args args, final String key, final String fallback) {
    final String text = args.optional(key, fallback);
    final List<Size> sizes = parse(text);
    if (sizes.isEmpty()) {
      throw new UsageException(
          "-P" + key + " takes sizes such as -P" + key + "=" + fallback + ", not " + text);
    }
    return sizes;
  }

  static Size size(final Args args, final String key, final String fallback) {
    final String text = args.optional(key, fallback);
    final List<Size> sizes = parse(text);
    if (sizes.size() != 1) {
      throw new UsageException(
          "-P" + key + " takes one size such as -P" + key + "=" + fallback + ", not " + text);
    }
    return sizes.get(0);
  }

  private static List<Size> parse(final String text) {
    try {
      final List<Size> sizes = Size.parseList(text);
      for (final Size size : sizes) {
        if (size.width() < 1 || size.height() < 1) {
          return List.of();
        }
      }
      return sizes;
    } catch (final IllegalArgumentException e) {
      return List.of();
    }
  }

  static Opening opening(final Args args, final String style, final List<Size> sizes) {
    final String open = args.flagOrValue("open", "false");
    return switch (open) {
      case "false" -> Opening.CLOSED;
      case "true" -> Opening.OPEN;
      case "upper" -> {
        if (!style.equals(Opening.UPPER_STYLE)) {
          throw new UsageException("-Popen=upper is for " + Opening.UPPER_STYLE + " only.");
        }
        if (sizes.stream().anyMatch(size -> size.height() < 2)) {
          throw new UsageException(
              "-Popen=upper needs a " + Opening.UPPER_STYLE + " at least two blocks tall.");
        }
        yield Opening.UPPER;
      }
      default -> throw new UsageException("-Popen takes true, false or upper, not " + open);
    };
  }

  static List<String> dyes(final Args args, final String style, final int sizes) {
    if (!args.given("dyes")) {
      return List.of();
    }
    if (!style.equals(STAINED_GLASS_DOOR)) {
      throw new UsageException("-Pdyes is for " + STAINED_GLASS_DOOR + " only.");
    }
    final List<String> dyes = List.of(args.required("dyes", "red,blue,undyed").split(",", -1));
    for (final String dye : dyes) {
      if (!DyedLeaves.DYES.contains(dye)) {
        throw new UsageException("-Pdyes takes dyes from " + DyedLeaves.DYES + ", not " + dye);
      }
    }
    if (dyes.size() != sizes) {
      throw new UsageException(
          "-Pdyes takes one dye per size: " + sizes + " sizes but " + dyes.size() + " dyes.");
    }
    return dyes;
  }

  static Optional<int[]> tint(final Args args) {
    if (!args.given("tint")) {
      return Optional.empty();
    }
    final String text = args.required("tint", "200,60,60");
    final String[] parts = text.split(",", -1);
    final int[] rgb = new int[3];
    try {
      if (parts.length != 3) {
        throw new NumberFormatException(text);
      }
      for (int i = 0; i < 3; i++) {
        rgb[i] = Integer.parseInt(parts[i].trim());
        if (rgb[i] < 0 || rgb[i] > 255) {
          throw new NumberFormatException(text);
        }
      }
    } catch (final NumberFormatException e) {
      throw new UsageException(
          "-Ptint takes red,green,blue from 0 to 255, such as -Ptint=200,60,60, not " + text);
    }
    return Optional.of(rgb);
  }

  static List<DoorLineup.Entry> entries(final Args args) {
    if (!args.given("styles")) {
      return List.of();
    }
    final List<DoorLineup.Entry> entries = new ArrayList<>();
    for (final String item :
        args.required("styles", "barn_door,sandstone_door=sandstone=red_sandstone")
            .split(",", -1)) {
      final String[] parts = item.split("=", -1);
      if (parts.length == 1 && !parts[0].isBlank()) {
        entries.add(new DoorLineup.Entry(parts[0], ModelSwap.NONE));
      } else if (parts.length == 3 && !parts[0].isBlank()) {
        entries.add(new DoorLineup.Entry(parts[0], ModelSwap.texture(parts[1], parts[2])));
      } else {
        throw new UsageException(
            "-Pstyles takes styles, each optionally with a texture swap, such as "
                + "-Pstyles=barn_door,sandstone_door=sandstone=red_sandstone, not "
                + item);
      }
    }
    return entries;
  }
}
