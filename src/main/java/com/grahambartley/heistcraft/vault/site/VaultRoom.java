package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.BlockBox;

public record VaultRoom(String name, BlockBox box) {

  public static final Codec<VaultRoom> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.STRING.fieldOf("name").forGetter(VaultRoom::name),
                      BlockBox.CODEC.fieldOf("box").forGetter(VaultRoom::box))
                  .apply(instance, VaultRoom::new));
}
