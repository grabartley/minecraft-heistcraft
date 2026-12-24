package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public record VaultSocket(
    Identifier pool,
    Identifier template,
    BlockPos pos,
    BlockRotation rotation,
    BlockBox box,
    BlockPos pivot,
    StructureLiquidSettings liquids,
    List<BlockPos> cleared) {

  public static final Codec<VaultSocket> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("pool").forGetter(VaultSocket::pool),
                      Identifier.CODEC.fieldOf("template").forGetter(VaultSocket::template),
                      BlockPos.CODEC.fieldOf("pos").forGetter(VaultSocket::pos),
                      BlockRotation.CODEC.fieldOf("rotation").forGetter(VaultSocket::rotation),
                      BlockBox.CODEC.fieldOf("box").forGetter(VaultSocket::box),
                      BlockPos.CODEC.fieldOf("pivot").forGetter(VaultSocket::pivot),
                      StructureLiquidSettings.codec
                          .optionalFieldOf("liquids", StructureLiquidSettings.IGNORE_WATERLOGGING)
                          .forGetter(VaultSocket::liquids),
                      BlockPos.CODEC
                          .listOf()
                          .optionalFieldOf("cleared", List.of())
                          .forGetter(VaultSocket::cleared))
                  .apply(instance, VaultSocket::new));

  public VaultSocket {
    pos = pos.toImmutable();
    pivot = pivot.toImmutable();
    cleared = List.copyOf(cleared);
  }

  public VaultSocket rolled(final Identifier variant, final List<BlockPos> spotsCleared) {
    return new VaultSocket(pool, variant, pos, rotation, box, pivot, liquids, spotsCleared);
  }

  public boolean encloses(final BlockBox other) {
    return box.contains(other.getMinX(), other.getMinY(), other.getMinZ())
        && box.contains(other.getMaxX(), other.getMaxY(), other.getMaxZ());
  }

  public boolean holdsVaultRoom() {
    return InteriorPlans.isVaultRoom(template.getPath());
  }
}
