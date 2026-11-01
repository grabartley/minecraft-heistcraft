package com.grahambartley.moredoors.vault.world;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.VaultType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.SpreadType;
import net.minecraft.world.gen.chunk.placement.StructurePlacementType;

public final class VaultPlacement extends RandomSpreadStructurePlacement {

  public static final MapCodec<VaultPlacement> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      VaultType.CODEC.fieldOf("vault").forGetter(placement -> placement.vault),
                      Codec.INT.fieldOf("salt").forGetter(VaultPlacement::getSalt))
                  .apply(instance, VaultPlacement::new));

  private final VaultType vault;

  public VaultPlacement(final VaultType vault, final int salt) {
    super(vault.spacing(), vault.separation(), SpreadType.LINEAR, salt);
    this.vault = vault;
  }

  public VaultType vault() {
    return vault;
  }

  public int regionSize() {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    return VaultSpread.scaled(vault.spacing(), config.vaultRarity(), vault.rarityPercent(config));
  }

  @Override
  public ChunkPos getStartChunk(final long seed, final int chunkX, final int chunkZ) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final int spacing = regionSize();
    final int separation =
        VaultSpread.separation(
            spacing,
            VaultSpread.scaled(
                vault.separation(), config.vaultRarity(), vault.rarityPercent(config)));
    final int regionX = Math.floorDiv(chunkX, spacing);
    final int regionZ = Math.floorDiv(chunkZ, spacing);
    final net.minecraft.util.math.random.ChunkRandom random =
        new net.minecraft.util.math.random.ChunkRandom(
            new net.minecraft.util.math.random.CheckedRandom(0L));
    random.setRegionSeed(seed, regionX, regionZ, getSalt());
    final int span = spacing - separation;
    return new ChunkPos(
        regionX * spacing + random.nextInt(span), regionZ * spacing + random.nextInt(span));
  }

  @Override
  public StructurePlacementType<?> getType() {
    return VaultWorldgen.placementType();
  }
}
