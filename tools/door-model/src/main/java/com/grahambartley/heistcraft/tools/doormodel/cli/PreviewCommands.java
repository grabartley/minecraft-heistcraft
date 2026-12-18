package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.families.SaloonDoor;
import com.grahambartley.heistcraft.tools.doormodel.preview.CellState;
import com.grahambartley.heistcraft.tools.doormodel.preview.DoorLineup;
import com.grahambartley.heistcraft.tools.doormodel.preview.DoorPreview;
import com.grahambartley.heistcraft.tools.doormodel.preview.HatchPreview;
import com.grahambartley.heistcraft.tools.doormodel.preview.Opening;
import com.grahambartley.heistcraft.tools.doormodel.preview.PanelDoors;
import com.grahambartley.heistcraft.tools.doormodel.preview.PanelPreview;
import com.grahambartley.heistcraft.tools.doormodel.preview.SaloonPreview;
import com.grahambartley.heistcraft.tools.doormodel.preview.Size;
import com.grahambartley.heistcraft.tools.doormodel.preview.VaultMechanism;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class PreviewCommands {

  private PreviewCommands() {}

  static String previewDoor(final Args args) {
    final String style = args.required("style", Inputs.DOOR_EXAMPLE);
    final List<Size> sizes = PreviewArgs.sizes(args, "sizes", DoorPreview.DEFAULT_SIZES);
    final Opening opening = PreviewArgs.opening(args, style);
    final List<String> dyes = PreviewArgs.dyes(args, style, sizes.size());
    if (args.given("flap") && !style.equals(CellState.PET_DOOR)) {
      throw new UsageException("-Pflap is for " + CellState.PET_DOOR + " only.");
    }
    final String flap = args.optional("flap", DoorPreview.DEFAULT_FLAP);
    if (!CellState.FLAPS.contains(flap)) {
      throw new UsageException("-Pflap takes one of " + CellState.FLAPS + ", not " + flap);
    }
    final boolean mechanism = args.flag("mechanism");
    if (mechanism && !style.equals(VaultMechanism.STYLE)) {
      throw new UsageException("-Pmechanism is for " + VaultMechanism.STYLE + " only.");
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
            flap,
            mechanism,
            atLeastZero("perRow", args.number("perRow", 0)),
            out,
            Inputs.vanilla()));
  }

  static String previewSaloon(final Args args) {
    final String swing = args.optional("swing", SaloonPreview.RESTING);
    if (!SaloonPreview.SWINGS.contains(swing)) {
      throw new UsageException("-Pswing takes one of " + SaloonPreview.SWINGS + ", not " + swing);
    }
    return SaloonPreview.render(
        new SaloonPreview.Options(
            Inputs.assets(args),
            swing,
            out(args, SaloonDoor.STYLE + (swing.equals(SaloonPreview.RESTING) ? "" : "_" + swing)),
            Inputs.vanilla()));
  }

  static String previewPanelDoor(final Args args) {
    final String style = args.required("style", Inputs.PANEL_DOOR_EXAMPLE);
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
            Inputs.vanilla()));
  }

  static String previewHatch(final Args args) {
    final String style = args.required("style", Inputs.HATCH_EXAMPLE);
    final double degrees = args.decimal("degrees", 0);
    if (degrees < 0 || degrees > 90) {
      throw new UsageException("-Pdegrees takes an angle from 0 to 90, not " + degrees);
    }
    final List<Size> sizes = PreviewArgs.sizes(args, "sizes", HatchPreview.DEFAULT_SIZES);
    final boolean split = !args.flag("noSplit");
    final int ring = atLeastZero("ring", args.number("ring", HatchPreview.DEFAULT_RING));
    final int shaft = atLeastZero("shaft", args.number("shaft", HatchPreview.DEFAULT_SHAFT));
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
            Inputs.vanilla()));
  }

  static String doorLineup(final Args args) {
    final int perRow = args.number("perRow", DoorLineup.DEFAULT_PER_ROW);
    if (perRow < 1) {
      throw new UsageException("-PperRow takes a whole number of 1 or more, not " + perRow);
    }
    final Size size = PreviewArgs.size(args, "size", DoorLineup.DEFAULT_SIZE);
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
            Inputs.vanilla()));
  }

  private static int atLeastZero(final String key, final int value) {
    if (value < 0) {
      throw new UsageException("-P" + key + " takes a whole number of 0 or more, not " + value);
    }
    return value;
  }

  private static Path out(final Args args, final String name) {
    return Path.of(args.optional("out", ArtFolder.preview(name).toString()));
  }
}
