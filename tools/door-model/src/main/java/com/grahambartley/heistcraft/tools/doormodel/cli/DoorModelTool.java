package com.grahambartley.heistcraft.tools.doormodel.cli;

import java.io.UncheckedIOException;
import java.nio.file.NoSuchFileException;

public final class DoorModelTool {

  private DoorModelTool() {}

  public static void main(final String[] argv) {
    try {
      System.out.println(run(Args.parse(argv)));
    } catch (final UsageException e) {
      System.err.println(e.getMessage());
      System.exit(2);
    } catch (final UncheckedIOException e) {
      if (!(e.getCause() instanceof NoSuchFileException missing)) {
        throw e;
      }
      System.err.println("Missing file: " + missing.getFile());
      System.exit(2);
    }
  }

  static String run(final Args args) {
    return switch (args.command()) {
      case "sliceDoor" -> SliceCommands.sliceDoor(args);
      case "composeDoor" -> ComposeCommands.composeDoor(args);
      case "doorEdges" -> SliceCommands.doorEdges(args);
      case "sliceHatch" -> SliceCommands.sliceHatch(args);
      case "hardwareSheet" -> AssetCommands.hardwareSheet(args);
      case "doorMaterials" -> AssetCommands.doorMaterials(args);
      case "previewDoor" -> PreviewCommands.previewDoor(args);
      case "previewHatch" -> PreviewCommands.previewHatch(args);
      case "doorLineup" -> PreviewCommands.doorLineup(args);
      case "previewSaloon" -> PreviewCommands.previewSaloon(args);
      case "previewPanelDoor" -> PreviewCommands.previewPanelDoor(args);
      default -> throw new UsageException("Unknown command " + args.command());
    };
  }
}
