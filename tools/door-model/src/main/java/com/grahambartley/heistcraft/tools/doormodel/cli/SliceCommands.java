package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.edges.DoorEdges;
import com.grahambartley.heistcraft.tools.doormodel.families.DoorFamilies;
import com.grahambartley.heistcraft.tools.doormodel.families.DoorFamily;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchSlicer;
import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.slice.DoorSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

final class SliceCommands {

  private SliceCommands() {}

  static String doorEdges(final Args args) {
    final Path assets = Inputs.assets(args);
    return "edge pull-in changed " + DoorEdges.run(assets) + " models";
  }

  static String sliceHatch(final Args args) {
    final String style = args.required("style", Inputs.SLICED_HATCH_EXAMPLE);
    refuseComposed(args, style);
    final String particle = args.required("particle", "minecraft:block/oak_planks");
    final Path assets = Inputs.assets(args);
    return style
        + ": wrote "
        + HatchSlicer.slice(style, Inputs.project(args, style), assets, particle)
        + " models";
  }

  static String sliceDoor(final Args args) {
    final String style = args.required("style", Inputs.SLICED_DOOR_EXAMPLE);
    refuseComposed(args, style);
    final Optional<DoorFamily> family = DoorFamilies.of(style);
    final int written =
        family.isPresent() ? sliceFamily(args, style, family.get()) : slicePlain(args, style);
    return style + ": wrote " + written + " models; " + doorEdges(args);
  }

  private static void refuseComposed(final Args args, final String style) {
    if (Files.isRegularFile(Inputs.recipe(args, style))) {
      throw new UsageException(style + " is composed from its recipe, so run composeDoor for it.");
    }
  }

  private static int sliceFamily(final Args args, final String style, final DoorFamily family) {
    final Path assets = Inputs.assets(args);
    final Project project = Inputs.project(args, style);
    family.sources().forEach(source -> Inputs.source(style, source));
    return family.slice(project, assets);
  }

  private static int slicePlain(final Args args, final String style) {
    if (!DoorMaterials.PANELS.containsKey(style)) {
      throw new UsageException(
          style + " has no recipe and no panel in DoorMaterials, so it cannot be sliced.");
    }
    final Path assets = Inputs.assets(args);
    return DoorSlicer.slice(style, Inputs.project(args, style), assets);
  }
}
