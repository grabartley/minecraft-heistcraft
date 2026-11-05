package com.grahambartley.moredoors.tools.doormodel.cli;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import com.grahambartley.moredoors.tools.doormodel.preview.DoorLineup;
import com.grahambartley.moredoors.tools.doormodel.preview.DoorPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.HatchPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.Size;
import java.nio.file.Path;
import java.util.List;

final class PreviewCommands {

  private static final String ASSETS_EXAMPLE = "src/main/resources/assets/more-doors";

  private PreviewCommands() {}

  static String previewDoor(final Args args) {
    final String style = args.required("style", "oak_vault_door");
    return DoorPreview.render(
        new DoorPreview.Options(
            style,
            Path.of(args.required("assets", ASSETS_EXAMPLE)),
            sizes(args, "sizes", DoorPreview.DEFAULT_SIZES),
            args.flag("open"),
            !args.flag("noSplit"),
            args.optional("wall", null),
            out(args, style),
            ArtFolder.vanilla()));
  }

  static String previewHatch(final Args args) {
    final String style = args.required("style", "oak_hatch");
    final double degrees = args.decimal("degrees", 0);
    if (degrees < 0 || degrees > 90) {
      throw new UsageException("-Pdegrees takes an angle from 0 to 90, not " + degrees);
    }
    return HatchPreview.render(
        new HatchPreview.Options(
            style,
            Path.of(args.required("assets", ASSETS_EXAMPLE)),
            sizes(args, "sizes", HatchPreview.DEFAULT_SIZES),
            degrees,
            !args.flag("noSplit"),
            args.optional("floor", HatchPreview.DEFAULT_FLOOR),
            args.optional("wall", HatchPreview.DEFAULT_WALL),
            args.number("ring", HatchPreview.DEFAULT_RING),
            args.number("shaft", HatchPreview.DEFAULT_SHAFT),
            args.flag("underside"),
            out(args, style),
            ArtFolder.vanilla()));
  }

  static String doorLineup(final Args args) {
    final int perRow = args.number("perRow", DoorLineup.DEFAULT_PER_ROW);
    if (perRow < 1) {
      throw new UsageException("-PperRow takes a whole number of 1 or more, not " + perRow);
    }
    return DoorLineup.render(
        new DoorLineup.Options(
            Path.of(args.required("assets", ASSETS_EXAMPLE)),
            sizes(args, "size", DoorLineup.DEFAULT_SIZE).get(0),
            perRow,
            out(args, "lineup"),
            ArtFolder.vanilla()));
  }

  private static List<Size> sizes(final Args args, final String key, final String fallback) {
    final String text = args.optional(key, fallback);
    try {
      final List<Size> sizes = Size.parseList(text);
      if (key.equals("size") && sizes.size() != 1) {
        throw new IllegalArgumentException(text);
      }
      for (final Size size : sizes) {
        if (size.width() < 1 || size.height() < 1) {
          throw new IllegalArgumentException(text);
        }
      }
      return sizes;
    } catch (final IllegalArgumentException e) {
      throw new UsageException(
          "-P"
              + key
              + " takes "
              + (key.equals("size") ? "one size" : "sizes")
              + " such as -P"
              + key
              + "="
              + fallback
              + ", not "
              + text);
    }
  }

  private static Path out(final Args args, final String name) {
    return Path.of(args.optional("out", ArtFolder.preview(name).toString()));
  }
}
