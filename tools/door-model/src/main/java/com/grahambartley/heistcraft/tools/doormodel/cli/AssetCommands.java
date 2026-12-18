package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.hardware.HardwareSheet;
import java.nio.file.Path;

final class AssetCommands {

  static final String HARDWARE_SHEET = Inputs.SHIPPED_ASSETS + "/textures/block/door_hardware.png";

  private AssetCommands() {}

  static String hardwareSheet(final Args args) {
    final Path out = Path.of(args.optional("out", HARDWARE_SHEET));
    return (HardwareSheet.write(out) ? "wrote " : "unchanged, the pixels already match: ") + out;
  }
}
