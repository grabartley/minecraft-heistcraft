package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryFixedCodec;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.CheckedRandom;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.SpreadType;
import net.minecraft.world.gen.chunk.placement.StructurePlacementType;

public final class VaultPlacement extends RandomSpreadStructurePlacement {

  private static final int LARGEST_SPREAD = 4096;

  public static final MapCodec<VaultPlacement> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              buildCodec(instance)
                  .and(Spread.CODEC.forGetter(VaultPlacement::spread))
                  .apply(instance, VaultPlacement::new));

  private final RegistryEntry<VaultType> vault;

  public VaultPlacement(
      final Vec3i locateOffset,
      final FrequencyReductionMethod frequencyReductionMethod,
      final float frequency,
      final int salt,
      final Optional<ExclusionZone> exclusionZone,
      final Spread spread) {
    super(
        locateOffset,
        frequencyReductionMethod,
        frequency,
        salt,
        exclusionZone,
        spread.spacing(),
        spread.separation(),
        spread.spreadType());
    this.vault = spread.vault();
  }

  private Spread spread() {
    return new Spread(vault, baseSpacing(), baseSeparation(), getSpreadType());
  }

  private int baseSpacing() {
    return super.getSpacing();
  }

  private int baseSeparation() {
    return super.getSeparation();
  }

  @Override
  public int getSpacing() {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    return VaultSpread.scaled(
        baseSpacing(), config.vaultRarity(), vault.value().rarityPercent(config));
  }

  @Override
  public int getSeparation() {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    return VaultSpread.separation(
        getSpacing(),
        VaultSpread.scaled(
            baseSeparation(), config.vaultRarity(), vault.value().rarityPercent(config)));
  }

  @Override
  public ChunkPos getStartChunk(final long seed, final int chunkX, final int chunkZ) {
    final int spacing = getSpacing();
    final int regionX = Math.floorDiv(chunkX, spacing);
    final int regionZ = Math.floorDiv(chunkZ, spacing);
    final ChunkRandom random = new ChunkRandom(new CheckedRandom(0L));
    random.setRegionSeed(seed, regionX, regionZ, getSalt());
    final int span = spacing - getSeparation();
    return new ChunkPos(
        regionX * spacing + getSpreadType().get(random, span),
        regionZ * spacing + getSpreadType().get(random, span));
  }

  @Override
  public StructurePlacementType<?> getType() {
    return VaultWorldgen.placementType();
  }

  public record Spread(
      RegistryEntry<VaultType> vault, int spacing, int separation, SpreadType spreadType) {

    static final MapCodec<Spread> CODEC =
        RecordCodecBuilder.mapCodec(
            instance ->
                instance
                    .group(
                        RegistryFixedCodec.of(VaultTypes.REGISTRY)
                            .fieldOf("vault")
                            .forGetter(Spread::vault),
                        Codec.intRange(1, LARGEST_SPREAD)
                            .fieldOf("spacing")
                            .forGetter(Spread::spacing),
                        Codec.intRange(0, LARGEST_SPREAD)
                            .fieldOf("separation")
                            .forGetter(Spread::separation),
                        SpreadType.CODEC
                            .optionalFieldOf("spread_type", SpreadType.LINEAR)
                            .forGetter(Spread::spreadType))
                    .apply(instance, Spread::new));
  }
}
