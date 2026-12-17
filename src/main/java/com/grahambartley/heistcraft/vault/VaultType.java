package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.world.VaultSpread;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record VaultType(
    List<LockMetal> metals,
    Optional<VaultSwitches> switches,
    Survey survey,
    Optional<Seals> seals,
    Optional<Identifier> failsafe,
    Milestones milestones,
    boolean furnacesMaskFootsteps) {

  private static final int LARGEST_PRICE = 64;
  private static final int HIGHEST_FENCE_LEVEL = 5;

  public static final Codec<VaultType> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      LockMetal.CODEC
                          .listOf(1, Integer.MAX_VALUE)
                          .fieldOf("metals")
                          .forGetter(VaultType::metals),
                      VaultSwitches.CODEC
                          .optionalFieldOf("switches")
                          .forGetter(VaultType::switches),
                      Survey.CODEC.fieldOf("survey").forGetter(VaultType::survey),
                      Seals.CODEC.optionalFieldOf("seals").forGetter(VaultType::seals),
                      Identifier.CODEC.optionalFieldOf("failsafe").forGetter(VaultType::failsafe),
                      Milestones.CODEC
                          .optionalFieldOf("milestones", Milestones.NONE)
                          .forGetter(VaultType::milestones),
                      Codec.BOOL
                          .optionalFieldOf("furnaces_mask_footsteps", false)
                          .forGetter(VaultType::furnacesMaskFootsteps))
                  .apply(instance, VaultType::new));

  public LockMetal topMetal() {
    return metals.getLast();
  }

  public boolean generates(final VaultConfig config) {
    return config.vaultsEnabled() && switches.map(found -> found.on(config)).orElse(true);
  }

  public int rarityPercent(final VaultConfig config) {
    return switches.map(found -> found.rarityPercent(config)).orElse(VaultSpread.WHOLE_PERCENT);
  }

  public boolean dropsSeals(final VaultConfig config) {
    return seals.map(found -> found.dueWith(config)).orElse(false);
  }

  public record Survey(int kitEmeralds, boolean kitSellsBesideFence, Optional<FenceSurvey> fence) {

    static final Codec<Survey> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.intRange(1, LARGEST_PRICE)
                            .fieldOf("kit_emeralds")
                            .forGetter(Survey::kitEmeralds),
                        Codec.BOOL
                            .optionalFieldOf("kit_sells_beside_fence", false)
                            .forGetter(Survey::kitSellsBesideFence),
                        FenceSurvey.CODEC.optionalFieldOf("fence").forGetter(Survey::fence))
                    .apply(instance, Survey::new));
  }

  public record FenceSurvey(int level, int emeralds) {

    static final Codec<FenceSurvey> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.intRange(1, HIGHEST_FENCE_LEVEL)
                            .fieldOf("level")
                            .forGetter(FenceSurvey::level),
                        Codec.intRange(1, LARGEST_PRICE)
                            .fieldOf("emeralds")
                            .forGetter(FenceSurvey::emeralds))
                    .apply(instance, FenceSurvey::new));
  }

  public record Seals(Optional<VaultSwitches> unless) {

    static final Codec<Seals> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(VaultSwitches.CODEC.optionalFieldOf("unless").forGetter(Seals::unless))
                    .apply(instance, Seals::new));

    boolean dueWith(final VaultConfig config) {
      return unless.map(other -> !other.on(config)).orElse(true);
    }
  }

  public record Milestones(
      Optional<DoorMilestone> quietTopPrize,
      Optional<DoorMilestone> escape,
      Optional<DoorMilestone> everyMetal) {

    public static final Milestones NONE =
        new Milestones(Optional.empty(), Optional.empty(), Optional.empty());

    static final Codec<Milestones> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        DoorMilestone.CODEC
                            .optionalFieldOf("quiet_top_prize")
                            .forGetter(Milestones::quietTopPrize),
                        DoorMilestone.CODEC.optionalFieldOf("escape").forGetter(Milestones::escape),
                        DoorMilestone.CODEC
                            .optionalFieldOf("every_metal")
                            .forGetter(Milestones::everyMetal))
                    .apply(instance, Milestones::new));
  }
}
