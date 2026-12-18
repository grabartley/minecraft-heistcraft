package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.RegistryKey;

public record BlueprintBinding(DimensionKey site, RegistryKey<VaultType> type, int run) {

  public static final Codec<BlueprintBinding> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      DimensionKey.CODEC.fieldOf("site").forGetter(BlueprintBinding::site),
                      VaultTypes.KEY_CODEC.fieldOf("type").forGetter(BlueprintBinding::type),
                      Codec.INT.fieldOf("run").forGetter(BlueprintBinding::run))
                  .apply(instance, BlueprintBinding::new));

  BlueprintBinding onRun(final int updated) {
    return new BlueprintBinding(site, type, updated);
  }
}
