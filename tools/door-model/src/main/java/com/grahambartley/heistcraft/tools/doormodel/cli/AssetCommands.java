package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.hardware.HardwareSheet;
import com.grahambartley.heistcraft.tools.doormodel.materials.MaterialsExport;
import java.nio.file.Path;

final class AssetCommands {

  static final String HARDWARE_SHEET = Inputs.SHIPPED_ASSETS + "/textures/block/door_hardware.png";

  private AssetCommands() {}

  static String hardwareSheet(final Args args) {
    final Path out = Path.of(args.optional("out", HARDWARE_SHEET));
    return (HardwareSheet.write(out) ? "wrote " : "unchanged, the pixels already match: ") + out;
  }

  static String doorMaterials(final Args args) {
    final Path out =
        Path.of(args.optional("out", ArtFolder.root().resolve("door_materials.json").toString()));
    MaterialsExport.write(out);
    return "wrote " + out;
  }
}
