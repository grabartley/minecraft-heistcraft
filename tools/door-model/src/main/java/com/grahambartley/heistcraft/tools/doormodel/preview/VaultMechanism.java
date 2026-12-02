package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class VaultMechanism {

  public static final String STYLE = "vault_door";
  public static final double COLLAR_Z = -8.5;
  public static final double WHEEL_Z = -9.5;

  private VaultMechanism() {}

  public static void stage(final Stage stage, final int width, final int height, final long atX) {
    final Path mechanism = stage.assets().resolve("models/block/mechanism");
    final Map<String, Object> wheel = JsonReader.object(mechanism.resolve("vault_wheel.json"));
    final Map<String, Object> collar = JsonReader.object(mechanism.resolve("vault_collar.json"));
    final List<int[]> leaves =
        width % 2 == 0
            ? List.of(new int[] {0, width / 2}, new int[] {width / 2, width - width / 2})
            : List.<int[]>of(new int[] {0, width});
    for (final int[] leaf : leaves) {
      final double centreX = atX + (leaf[0] + leaf[1] / 2.0) * 16 - 8;
      final long centreY = height * 8L - 8;
      stage.add(collar, 0L, Docs.numbers(centreX, centreY, COLLAR_Z));
      stage.add(wheel, 0L, Docs.numbers(centreX, centreY, WHEEL_Z));
    }
  }
}
