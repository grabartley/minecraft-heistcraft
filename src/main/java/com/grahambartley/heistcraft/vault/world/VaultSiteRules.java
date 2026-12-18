package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.gen.chunk.placement.StructurePlacement.ExclusionZone;

public record VaultSiteRules(
    Optional<VaultFooting> footing,
    Optional<VaultSiting> siting,
    int wards,
    List<VaultOpening> openings,
    List<ExclusionZone> avoids,
    Optional<VaultBiomeShun> shuns) {

  private static final int LARGEST_WARD_COUNT = 8;

  public static final MapCodec<VaultSiteRules> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      VaultFooting.CODEC
                          .optionalFieldOf("footing")
                          .forGetter(VaultSiteRules::footing),
                      VaultSiting.CODEC.optionalFieldOf("siting").forGetter(VaultSiteRules::siting),
                      Codec.intRange(1, LARGEST_WARD_COUNT)
                          .optionalFieldOf("wards", 1)
                          .forGetter(VaultSiteRules::wards),
                      VaultOpening.CODEC
                          .listOf()
                          .optionalFieldOf("openings", List.of())
                          .forGetter(VaultSiteRules::openings),
                      ExclusionZone.CODEC
                          .listOf()
                          .optionalFieldOf("avoids", List.of())
                          .forGetter(VaultSiteRules::avoids),
                      VaultBiomeShun.CODEC
                          .optionalFieldOf("shuns")
                          .forGetter(VaultSiteRules::shuns))
                  .apply(instance, VaultSiteRules::new));
}
