package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.block.DoorColumn;
import com.grahambartley.heistcraft.block.DoorSegment;
import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public final class DyedDoorModelIds {

  private static final String BLOCK_FOLDER = "block/";
  private static final List<String> SWINGS = List.of("", "_open");

  private DyedDoorModelIds() {}

  public static List<Identifier> allFor(final String style) {
    final List<Identifier> ids = new ArrayList<>();
    for (final DoorDye dye : DoorDye.values()) {
      for (final DoorSegment segment : DoorSegment.values()) {
        for (final DoorColumn column : DoorColumn.values()) {
          for (final DoorHinge hinge : DoorHinge.values()) {
            for (final String swing : SWINGS) {
              ids.add(
                  Identifier.of(
                      HeistCraft.MOD_ID,
                      prefix(style, dye)
                          + segment.asString()
                          + "_"
                          + column.asString()
                          + "_"
                          + hinge.asString()
                          + swing));
            }
          }
        }
      }
    }
    return ids;
  }

  public static Optional<Identifier> recoloured(
      final Identifier undyed, final String style, final DoorDye dye) {
    final String undyedPrefix = prefix(style, DoorDye.UNDYED);
    if (!undyed.getNamespace().equals(HeistCraft.MOD_ID)
        || !undyed.getPath().startsWith(undyedPrefix)) {
      return Optional.empty();
    }
    return Optional.of(
        Identifier.of(
            HeistCraft.MOD_ID,
            prefix(style, dye) + undyed.getPath().substring(undyedPrefix.length())));
  }

  private static String prefix(final String style, final DoorDye dye) {
    return BLOCK_FOLDER + style + "_" + dye.asString() + "_";
  }
}
