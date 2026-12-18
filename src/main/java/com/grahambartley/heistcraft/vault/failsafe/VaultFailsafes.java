package com.grahambartley.heistcraft.vault.failsafe;

import com.google.common.base.Suppliers;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class VaultFailsafes {

  private static final Map<Identifier, Supplier<VaultFailsafe>> BY_ID = new HashMap<>();

  public static final Codec<Identifier> ID_CODEC =
      Identifier.CODEC.validate(
          id ->
              BY_ID.containsKey(id)
                  ? DataResult.success(id)
                  : DataResult.error(() -> "No vault failsafe is named " + id));

  private VaultFailsafes() {}

  public static void install(final Identifier id, final Supplier<VaultFailsafe> failsafe) {
    BY_ID.put(id, Suppliers.memoize(failsafe::get));
  }

  public static VaultFailsafe at(final World world, final VaultSite site) {
    return of(VaultTypes.of(world, site.type()));
  }

  public static VaultFailsafe of(final VaultType type) {
    return type.failsafe().map(id -> BY_ID.get(id).get()).orElse(BellOnlyFailsafe.INSTANCE);
  }
}
