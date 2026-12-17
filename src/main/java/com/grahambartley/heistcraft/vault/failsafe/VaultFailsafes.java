package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class VaultFailsafes {

  private static final Map<Identifier, VaultFailsafe> BY_ID = new HashMap<>();

  private VaultFailsafes() {}

  public static void install(final Identifier id, final VaultFailsafe failsafe) {
    BY_ID.put(id, failsafe);
  }

  public static VaultFailsafe at(final World world, final VaultSite site) {
    return of(VaultTypes.of(world, site.type()));
  }

  public static VaultFailsafe of(final VaultType type) {
    return type.failsafe()
        .map(
            id -> {
              final VaultFailsafe found = BY_ID.get(id);
              if (found == null) {
                throw new IllegalStateException("No vault failsafe is named " + id);
              }
              return found;
            })
        .orElse(BellOnlyFailsafe.INSTANCE);
  }
}
