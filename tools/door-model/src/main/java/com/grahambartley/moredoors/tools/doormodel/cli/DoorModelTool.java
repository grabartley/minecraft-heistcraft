package com.grahambartley.moredoors.tools.doormodel.cli;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import com.grahambartley.moredoors.tools.doormodel.edges.DoorEdges;
import com.grahambartley.moredoors.tools.doormodel.families.DoorFamilies;
import com.grahambartley.moredoors.tools.doormodel.families.DoorFamily;
import com.grahambartley.moredoors.tools.doormodel.hardware.HardwareSheet;
import com.grahambartley.moredoors.tools.doormodel.hatch.HatchSlicer;
import com.grahambartley.moredoors.tools.doormodel.slice.DoorSlicer;
import com.grahambartley.moredoors.tools.doormodel.slice.Project;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class DoorModelTool {

  private DoorModelTool() {}

  public static void main(final String[] argv) {
    try {
      System.out.println(run(Args.parse(argv)));
    } catch (final UsageException e) {
      System.err.println(e.getMessage());
      System.exit(2);
    }
  }

  static String run(final Args args) {
    return switch (args.command()) {
      case "sliceDoor" -> sliceDoor(args);
      case "doorEdges" -> doorEdges(args);
      case "sliceHatch" -> sliceHatch(args);
      case "hardwareSheet" -> hardwareSheet(args);
      default -> throw new UsageException("Unknown command " + args.command());
    };
  }

  private static String doorEdges(final Args args) {
    final Path assets = Path.of(args.required("assets", "src/main/resources/assets/more-doors"));
    return "edge pull-in changed " + DoorEdges.run(assets) + " models";
  }

  private static String sliceHatch(final Args args) {
    final String style = args.required("style", "oak_hatch");
    final Path assets = Path.of(args.required("assets", "src/main/resources/assets/more-doors"));
    final String particle = args.required("particle", "minecraft:block/oak_planks");
    final Path project = Path.of(args.optional("project", ArtFolder.project(style).toString()));
    return style
        + ": wrote "
        + HatchSlicer.slice(style, Project.load(project), assets, particle)
        + " models";
  }

  private static String hardwareSheet(final Args args) {
    final Path out =
        Path.of(
            args.required(
                "out", "src/main/resources/assets/more-doors/textures/block/door_hardware.png"));
    HardwareSheet.write(out);
    return "wrote " + out;
  }

  private static final List<String> GENERIC_OPTIONS =
      List.of("profile", "noPanel", "framed", "cull", "head");

  private static String sliceDoor(final Args args) {
    final String style = args.required("style", "oak_vault_door");
    final Path assets = Path.of(args.required("assets", "src/main/resources/assets/more-doors"));
    final Path project = Path.of(args.optional("project", ArtFolder.project(style).toString()));
    final Optional<DoorFamily> family = DoorFamilies.of(style, ArtFolder.root());
    final int written;
    if (family.isPresent()) {
      for (final String option : GENERIC_OPTIONS) {
        if (args.given(option)) {
          throw new UsageException(
              style + " is sliced by its own family, so -P" + option + " does not apply.");
        }
      }
      written = family.get().slice(Project.load(project), assets);
    } else {
      written = DoorSlicer.slice(style, Project.load(project), assets, options(args));
    }
    return style + ": wrote " + written + " models; " + doorEdges(args);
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
