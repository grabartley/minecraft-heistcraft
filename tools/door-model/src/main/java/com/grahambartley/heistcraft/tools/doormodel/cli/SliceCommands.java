package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.edges.DoorEdges;
import com.grahambartley.heistcraft.tools.doormodel.families.DoorFamilies;
import com.grahambartley.heistcraft.tools.doormodel.families.DoorFamily;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.DoorSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class SliceCommands {

  static final List<String> GENERIC_OPTIONS =
      List.of("profile", "noPanel", "framed", "cull", "head");

  private SliceCommands() {}

  static String doorEdges(final Args args) {
    final Path assets = Inputs.assets(args);
    return "edge pull-in changed " + DoorEdges.run(assets) + " models";
  }

  static String sliceHatch(final Args args) {
    final String style = args.required("style", Inputs.HATCH_EXAMPLE);
    if (Files.isRegularFile(Path.of(ComposeCommands.RECIPES, style + ".json"))) {
      throw new UsageException(style + " is composed from its recipe, so run composeDoor for it.");
    }
    final String particle = args.required("particle", "minecraft:block/oak_planks");
    final Path assets = Inputs.assets(args);
    return style
        + ": wrote "
        + HatchSlicer.slice(style, Inputs.project(args, style), assets, particle)
        + " models";
  }

  static String sliceDoor(final Args args) {
    final String style = args.required("style", Inputs.DOOR_EXAMPLE);
    final Optional<DoorFamily> family = DoorFamilies.of(style, ArtFolder.root());
    final int written =
        family.isPresent() ? sliceFamily(args, style, family.get()) : slicePlain(args, style);
    return style + ": wrote " + written + " models; " + doorEdges(args);
  }

  private static int sliceFamily(final Args args, final String style, final DoorFamily family) {
    for (final String option : GENERIC_OPTIONS) {
      if (args.given(option)) {
        throw new UsageException(
            style + " is sliced by its own family, so -P" + option + " does not apply.");
      }
    }
    final Path assets = Inputs.assets(args);
    final Project project = Inputs.project(args, style);
    family.sources().forEach(source -> Inputs.source(style, source));
    return family.slice(project, assets);
  }

  private static int slicePlain(final Args args, final String style) {
    final DoorSlicer.Options options = options(args);
    final Path assets = Inputs.assets(args);
    return DoorSlicer.slice(style, Inputs.project(args, style), assets, options);
  }

  private static DoorSlicer.Options options(final Args args) {
    final String profile = args.optional("profile", "swing");
    if (!profile.equals("swing") && !profile.equals("panel")) {
      throw new UsageException("-Pprofile takes swing or panel, not " + profile);
    }
    final double head = args.decimal("head", 0);
    if (head < 0 || head >= 1) {
      throw new UsageException("-Phead takes a fraction of a block from 0 up to 1, not " + head);
    }
    return new DoorSlicer.Options(
        profile.equals("swing") ? DoorSlicer.Profile.SWING : DoorSlicer.Profile.PANEL,
        !args.flag("noPanel"),
        args.flag("framed"),
        args.flag("cull"),
        head);
  }
}
