package com.grahambartley.moredoors.tools.doormodel.cli;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import com.grahambartley.moredoors.tools.doormodel.families.PanelDoors;
import com.grahambartley.moredoors.tools.doormodel.families.PetDoor;
import com.grahambartley.moredoors.tools.doormodel.families.SaloonDoor;
import com.grahambartley.moredoors.tools.doormodel.preview.DoorLineup;
import com.grahambartley.moredoors.tools.doormodel.preview.DoorPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.HatchPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.Opening;
import com.grahambartley.moredoors.tools.doormodel.preview.PanelPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.SaloonPreview;
import com.grahambartley.moredoors.tools.doormodel.preview.Size;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class PreviewCommands {

  private static final String VAULT_DOOR = "vault_door";

  private PreviewCommands() {}

  static String previewDoor(final Args args) {
    final String style = args.required("style", Inputs.DOOR_EXAMPLE);
    final List<Size> sizes = PreviewArgs.sizes(args, "sizes", DoorPreview.DEFAULT_SIZES);
    final Opening opening = PreviewArgs.opening(args, style);
    final List<String> dyes = PreviewArgs.dyes(args, style, sizes.size());
    if (args.given("flap") && !style.equals(PetDoor.STYLE)) {
      throw new UsageException("-Pflap is for " + PetDoor.STYLE + " only.");
    }
    final boolean mechanism = args.flag("mechanism");
    if (mechanism && !style.equals(VAULT_DOOR)) {
      throw new UsageException("-Pmechanism is for " + VAULT_DOOR + " only.");
    }
    final boolean split = !args.flag("noSplit");
    final Path out = out(args, style);
    return DoorPreview.render(
        new DoorPreview.Options(
            style,
            Inputs.assets(args),
            sizes,
            opening,
            split,
            args.optional("wall", null),
            dyes,
            args.optional("flap", DoorPreview.DEFAULT_FLAP),
            mechanism,
            out,
            ArtFolder.vanilla()));
  }

  static String previewSaloon(final Args args) {
    final String swing = args.optional("swing", "resting");
    if (!SaloonPreview.SWINGS.contains(swing)) {
      throw new UsageException("-Pswing takes one of " + SaloonPreview.SWINGS + ", not " + swing);
    }
    return SaloonPreview.render(
        new SaloonPreview.Options(
            Inputs.assets(args),
            swing,
            out(args, SaloonDoor.STYLE + (swing.equals("resting") ? "" : "_" + swing)),
            ArtFolder.vanilla()));
  }

  static String previewPanelDoor(final Args args) {
    final String style = args.required("style", "shoji_door");
    if (!PanelDoors.DOORS.containsKey(style)) {
      throw new UsageException(
          "-Pstyle takes a panel door, one of "
              + PanelDoors.DOORS.keySet().stream().sorted().toList()
              + ", not "
              + style);
    }
    final double progress = args.decimal("progress", 0);
    if (progress < 0 || progress > 1) {
      throw new UsageException(
          "-Pprogress takes how far open the door is, from 0 to 1, not " + progress);
    }
    final List<Size> sizes = PreviewArgs.sizes(args, "sizes", PanelPreview.DEFAULT_SIZES);
    final Optional<int[]> tint = PreviewArgs.tint(args);
    final Path out = out(args, style + "_stage_" + (int) (progress * 100));
    return PanelPreview.render(
        new PanelPreview.Options(
            style,
            Inputs.assets(args),
            sizes,
            progress,
            args.optional("wall", null),
            tint,
            out,
            ArtFolder.vanilla()));
  }

  static String previewHatch(final Args args) {
    final String style = args.required("style", Inputs.HATCH_EXAMPLE);
    final double degrees = args.decimal("degrees", 0);
    if (degrees < 0 || degrees > 90) {
      throw new UsageException("-Pdegrees takes an angle from 0 to 90, not " + degrees);
    }
    final List<Size> sizes = PreviewArgs.sizes(args, "sizes", HatchPreview.DEFAULT_SIZES);
    final boolean split = !args.flag("noSplit");
    final int ring = args.number("ring", HatchPreview.DEFAULT_RING);
    final int shaft = args.number("shaft", HatchPreview.DEFAULT_SHAFT);
    final boolean underside = args.flag("underside");
    final Path out = out(args, style);
    return HatchPreview.render(
        new HatchPreview.Options(
            style,
            Inputs.assets(args),
            sizes,
            degrees,
            split,
            args.optional("floor", HatchPreview.DEFAULT_FLOOR),
            args.optional("wall", HatchPreview.DEFAULT_WALL),
            ring,
            shaft,
            underside,
            out,
            ArtFolder.vanilla()));
  }

  static String doorLineup(final Args args) {
    final int perRow = args.number("perRow", DoorLineup.DEFAULT_PER_ROW);
    if (perRow < 1) {
      throw new UsageException("-PperRow takes a whole number of 1 or more, not " + perRow);
    }
    final Size size = PreviewArgs.sizes(args, "size", DoorLineup.DEFAULT_SIZE).get(0);
    final List<DoorLineup.Entry> entries = PreviewArgs.entries(args);
    final Path out = out(args, "lineup");
    return DoorLineup.render(
        new DoorLineup.Options(
            Inputs.assets(args),
            size,
            perRow,
            entries,
            args.optional("wall", null),
            out,
            ArtFolder.vanilla()));
  }

  private static Path out(final Args args, final String name) {
    return Path.of(args.optional("out", ArtFolder.preview(name).toString()));
  }
}
