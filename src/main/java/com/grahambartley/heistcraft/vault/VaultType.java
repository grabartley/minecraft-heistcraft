package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.fence.FencePlan;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafes;
import com.grahambartley.heistcraft.vault.unique.VaultUniques;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.village.VillagerData;

public record VaultType(
    List<LockMetal> metals,
    Optional<VaultSwitches> switches,
    Survey survey,
    Optional<Seals> seals,
    Optional<Identifier> failsafe,
    Milestones milestones,
    boolean furnacesMaskFootsteps,
    int depositBoxes,
    Optional<BoxRolls> boxRolls,
    Optional<VaultUniques> uniques,
    int skillExperience) {

  public static final int DEFAULT_SKILL_EXPERIENCE = 200;

  private static final int DEFAULT_RARITY_PERCENT = 100;
  private static final int MOST_SKILL_EXPERIENCE = 100_000;
  private static final int MOST_DEPOSIT_BOXES = 64;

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
                      VaultFailsafes.ID_CODEC
                          .optionalFieldOf("failsafe")
                          .forGetter(VaultType::failsafe),
                      Milestones.CODEC
                          .optionalFieldOf("milestones", Milestones.NONE)
                          .forGetter(VaultType::milestones),
                      Codec.BOOL
                          .optionalFieldOf("furnaces_mask_footsteps", false)
                          .forGetter(VaultType::furnacesMaskFootsteps),
                      Codec.intRange(0, MOST_DEPOSIT_BOXES)
                          .optionalFieldOf("deposit_boxes", 0)
                          .forGetter(VaultType::depositBoxes),
                      BoxRolls.CODEC.optionalFieldOf("box_rolls").forGetter(VaultType::boxRolls),
                      VaultUniques.CODEC.optionalFieldOf("uniques").forGetter(VaultType::uniques),
                      Codec.intRange(0, MOST_SKILL_EXPERIENCE)
                          .optionalFieldOf("skill_experience", DEFAULT_SKILL_EXPERIENCE)
                          .forGetter(VaultType::skillExperience))
                  .apply(instance, VaultType::new));

  public LockMetal topMetal() {
    return metals.getLast();
  }

  public boolean generates(final VaultConfig config) {
    return config.vaultsEnabled() && switches.map(found -> found.on(config)).orElse(true);
  }

  public int rarityPercent(final VaultConfig config) {
    return switches.map(found -> found.rarityPercent(config)).orElse(DEFAULT_RARITY_PERCENT);
  }

  public boolean dropsSeals(final VaultConfig config) {
    return seals.map(found -> found.dueWith(config)).orElse(false);
  }

  public record BoxRolls(int min, int max) {
    public static final int MOST = 16;

    static final Codec<BoxRolls> CODEC =
        RecordCodecBuilder.<BoxRolls>create(
                instance ->
                    instance
                        .group(
                            Codec.intRange(1, MOST).fieldOf("min").forGetter(BoxRolls::min),
                            Codec.intRange(1, MOST).fieldOf("max").forGetter(BoxRolls::max))
                        .apply(instance, BoxRolls::new))
            .validate(
                rolls ->
                    rolls.min() <= rolls.max()
                        ? DataResult.success(rolls)
                        : DataResult.error(
                            () -> "box_rolls min " + rolls.min() + " is over max " + rolls.max()));
  }

  public record Survey(int kitEmeralds, boolean kitSellsBesideFence, Optional<FenceSurvey> fence) {

    static final Codec<Survey> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Codec.intRange(1, FencePlan.MOST_EMERALDS_IN_A_SLOT)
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
                        Codec.intRange(1, VillagerData.MAX_LEVEL)
                            .fieldOf("level")
                            .forGetter(FenceSurvey::level),
                        Codec.intRange(1, FencePlan.MOST_EMERALDS_IN_A_SLOT)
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
