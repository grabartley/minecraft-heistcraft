package com.grahambartley.moredoors.tools.doormodel.cli;

import com.grahambartley.moredoors.tools.doormodel.slice.DoorSlicer;
import com.grahambartley.moredoors.tools.doormodel.slice.Project;
import java.nio.file.Path;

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
      default -> throw new UsageException("Unknown command " + args.command());
    };
  }

  private static String sliceDoor(final Args args) {
    final String style = args.required("style", "oak_vault_door");
    final Path assets = Path.of(args.required("assets", "src/main/resources/assets/more-doors"));
    final Path project = Path.of(args.optional("project", ArtFolder.project(style).toString()));
    final String profile = args.optional("profile", "swing");
    if (!profile.equals("swing") && !profile.equals("panel")) {
      throw new UsageException("-Pprofile takes swing or panel, not " + profile);
    }
    final DoorSlicer.Options options =
        new DoorSlicer.Options(
            profile.equals("swing") ? DoorSlicer.Profile.SWING : DoorSlicer.Profile.PANEL,
            !args.flag("noPanel"),
            args.flag("framed"));
    final int written = DoorSlicer.slice(style, Project.load(project), assets, options);
    return style + ": wrote " + written + " models";
  }
}
