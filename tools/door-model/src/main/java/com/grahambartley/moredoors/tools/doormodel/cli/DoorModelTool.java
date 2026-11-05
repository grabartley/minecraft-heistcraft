package com.grahambartley.moredoors.tools.doormodel.cli;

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
      case "sliceDoor" -> SliceCommands.sliceDoor(args);
      case "doorEdges" -> SliceCommands.doorEdges(args);
      case "sliceHatch" -> SliceCommands.sliceHatch(args);
      case "hardwareSheet" -> SliceCommands.hardwareSheet(args);
      case "doorMaterials" -> SliceCommands.doorMaterials(args);
      case "previewDoor" -> PreviewCommands.previewDoor(args);
      case "previewHatch" -> PreviewCommands.previewHatch(args);
      case "doorLineup" -> PreviewCommands.doorLineup(args);
      case "previewSaloon" -> PreviewCommands.previewSaloon(args);
      case "previewPanelDoor" -> PreviewCommands.previewPanelDoor(args);
      default -> throw new UsageException("Unknown command " + args.command());
    };
  }
}
