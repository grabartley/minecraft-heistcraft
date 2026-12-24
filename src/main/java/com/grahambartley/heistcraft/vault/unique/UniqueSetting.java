package com.grahambartley.heistcraft.vault.unique;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.minecraft.util.StringIdentifiable;

public enum UniqueSetting implements StringIdentifiable {
  SKELETON_KEY("skeleton_key", VaultConfig::skeletonKeyEnabled);

  static final Codec<UniqueSetting> CODEC = StringIdentifiable.createCodec(UniqueSetting::values);

  private final String id;
  private final Predicate<VaultConfig> on;

  UniqueSetting(final String id, final Predicate<VaultConfig> on) {
    this.id = id;
    this.on = on;
  }

  boolean on(final VaultConfig config) {
    return on.test(config);
  }

  @Override
  public String asString() {
    return id;
  }
}
