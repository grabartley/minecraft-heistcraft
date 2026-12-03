package com.grahambartley.heistcraft.vault.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.gen.chunk.placement.StructurePlacement.ExclusionZone;

public record VaultSiteRules(
    Optional<VaultFooting> footing,
    Optional<VaultGround> ground,
    int wards,
    List<VaultOpening> openings,
    int cover,
    List<VaultApproachSpec> approaches,
    List<ExclusionZone> avoids,
    Optional<VaultBiomeShun> shuns) {

  private static final int LARGEST_WARD_COUNT = 8;
  private static final int DEEPEST_COVER = 32;

  public static final MapCodec<VaultSiteRules> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      VaultFooting.CODEC
                          .optionalFieldOf("footing")
                          .forGetter(VaultSiteRules::footing),
                      VaultGround.CODEC.optionalFieldOf("ground").forGetter(VaultSiteRules::ground),
                      Codec.intRange(1, LARGEST_WARD_COUNT)
                          .optionalFieldOf("wards", 1)
                          .forGetter(VaultSiteRules::wards),
                      VaultOpening.CODEC
                          .listOf()
                          .optionalFieldOf("openings", List.of())
                          .forGetter(VaultSiteRules::openings),
                      Codec.intRange(0, DEEPEST_COVER)
                          .optionalFieldOf("cover", 0)
                          .forGetter(VaultSiteRules::cover),
                      VaultApproachSpec.CODEC
                          .listOf()
                          .optionalFieldOf("approaches", List.of())
                          .forGetter(VaultSiteRules::approaches),
                      ExclusionZone.CODEC
                          .listOf()
                          .optionalFieldOf("avoids", List.of())
                          .forGetter(VaultSiteRules::avoids),
                      VaultBiomeShun.CODEC
                          .optionalFieldOf("shuns")
                          .forGetter(VaultSiteRules::shuns))
                  .apply(instance, VaultSiteRules::new));
}
