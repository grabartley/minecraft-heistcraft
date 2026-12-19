package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import java.util.Optional;
import java.util.Set;

public final class RoomNames {

  private static final String VAULT_FOLDER = "vault/";
  private static final int ROOM_PATH_PARTS = 3;
  private static final Set<String> SHELL_PIECES =
      Set.of("skin_side", "skin_end", "vault_roof", "vault_keel");

  private RoomNames() {}

  public static Optional<String> of(final String templatePath) {
    if (InteriorPlans.isRoomPath(templatePath)) {
      final String[] parts = templatePath.substring(InteriorPlans.ROOMS_FOLDER.length()).split("/");
      return parts.length == ROOM_PATH_PARTS
          ? Optional.of(parts[0] + "." + withoutVariant(parts[2]))
          : Optional.empty();
    }
    if (!templatePath.startsWith(VAULT_FOLDER)) {
      return Optional.empty();
    }
    final String[] parts = templatePath.substring(VAULT_FOLDER.length()).split("/");
    if (parts.length < 2) {
      return Optional.empty();
    }
    final String piece = withoutVariant(parts[parts.length - 1]);
    return SHELL_PIECES.contains(piece) ? Optional.empty() : Optional.of(parts[0] + "." + piece);
  }

  public static String translationKey(final String room) {
    return "heistcraft.room." + room;
  }

  private static String withoutVariant(final String piece) {
    final int cut = piece.lastIndexOf('_');
    return cut > 0 && piece.length() - cut == 2 ? piece.substring(0, cut) : piece;
  }
}
