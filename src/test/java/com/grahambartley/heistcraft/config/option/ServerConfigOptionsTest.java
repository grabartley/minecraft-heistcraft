package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ServerConfigOptionsTest {

  @Test
  @DisplayName("the server's sections run from sizes through to built-in locks")
  void listsItsSections() {
    assertEquals(
        List.of(
            SizeOptions.section(),
            SlidingOptions.section(),
            LockOptions.section(),
            KnockingOptions.section(),
            AdvancementOptions.section(),
            LootOptions.section(),
            CamouflageOptions.section(),
            HatchOptions.section(),
            BuiltInLockOptions.section(),
            GateLeverOptions.section(),
            SwitchOptions.section(),
            AlarmOptions.section(),
            LocksmithOptions.section(),
            VaultOptions.section(),
            FenceOptions.section(),
            HeistOptions.section(),
            GunOptions.section(),
            WantedOptions.section(),
            GoreOptions.section(),
            JobOptions.section(),
            SkillOptions.section()),
        ServerConfigOptions.sections());
  }

  @Test
  @DisplayName("every option of every section is listed once, in section order")
  void listsEveryOptionOnce() {
    final List<ConfigOption<HeistCraftConfig>> all = ServerConfigOptions.all();

    assertEquals(
        SizeOptions.options().size()
            + SlidingOptions.options().size()
            + LockOptions.options().size()
            + KnockingOptions.options().size()
            + AdvancementOptions.options().size()
            + LootOptions.options().size()
            + CamouflageOptions.options().size()
            + HatchOptions.options().size()
            + BuiltInLockOptions.options().size()
            + GateLeverOptions.options().size()
            + SwitchOptions.options().size()
            + AlarmOptions.options().size()
            + LocksmithOptions.options().size()
            + VaultOptions.options().size()
            + FenceOptions.options().size()
            + HeistOptions.options().size()
            + GunOptions.options().size()
            + WantedOptions.options().size()
            + GoreOptions.options().size()
            + JobOptions.options().size()
            + SkillOptions.options().size(),
        all.size());
    assertEquals(all.size(), all.stream().map(ConfigOption::id).collect(Collectors.toSet()).size());
    assertEquals(SizeOptions.options(), all.subList(0, SizeOptions.options().size()));
  }

  @Test
  @DisplayName("every option is found again by the id an edit sends it under")
  void findsEveryOptionById() {
    for (final ConfigOption<HeistCraftConfig> option : ServerConfigOptions.all()) {
      assertEquals(Optional.of(option), ServerConfigOptions.named(option.id()));
    }
  }

  @Test
  @DisplayName("every option names the section it was declared in")
  void findsEachOptionsSection() {
    for (final ConfigSection<HeistCraftConfig> section : ServerConfigOptions.sections()) {
      for (final ConfigOption<HeistCraftConfig> option : section.options()) {
        assertEquals(section, ServerConfigOptions.sectionOf(option));
      }
    }
  }

  @Test
  @DisplayName("an option from no section is refused rather than guessed at")
  void refusesAnOptionFromNoSection() {
    final ConfigOption<HeistCraftConfig> stray =
        new BooleanOption<>("stray.flag", config -> true, (config, value) -> config);

    assertThrows(IllegalArgumentException.class, () -> ServerConfigOptions.sectionOf(stray));
  }

  @ParameterizedTest
  @ValueSource(strings = {"slideSpeed", "sliding.slideSpeed", ""})
  @DisplayName("an id no option carries finds nothing")
  void findsNothingForAnUnknownId(final String id) {
    assertEquals(Optional.empty(), ServerConfigOptions.named(id));
  }

  @Test
  @DisplayName("the option ids are exactly the ones the command tree offers")
  void idsMatchTheCommandSurface() {
    assertEquals(
        Set.of(
            "size.minDoorHeight",
            "size.maxDoorHeight",
            "size.minDoorWidth",
            "size.maxDoorWidth",
            "size.splitWideDoorsIntoDoubleDoors",
            "sliding.slidingDoorsEnabled",
            "sliding.automaticOpeningEnabled",
            "sliding.automaticDetectionDistance",
            "locks.locksEnabled",
            "locks.lockpickingEnabled",
            "locks.keyringCapacity",
            "locks.dropLockOnBreak",
            "locks.pickDuration.gold",
            "locks.pickDuration.copper",
            "locks.pickDuration.iron",
            "locks.pickDuration.diamond",
            "locks.minigameEnabled",
            "knocking.knockingEnabled",
            "knocking.knockRadius",
            "knocking.knockVolume",
            "knocking.doorbellsEnabled",
            "knocking.doorbellRadius",
            "knocking.doorbellVolume",
            "knocking.doorbellCooldown",
            "advancements.advancementGoalXp",
            "advancements.advancementChallengeXp",
            "loot.worldLootEnabled",
            "loot.worldLootWeight",
            "loot.lockLootEnabled",
            "loot.pickLootEnabled",
            "camouflage.camouflageHidesLock",
            "camouflage.camouflagePickByHand",
            "camouflage.camouflageCopiesTinted",
            "hatches.minHatchSize",
            "hatches.maxHatchSize",
            "hatches.splitWideHatches",
            "hatches.trapdoorLocksEnabled",
            "builtInLocks.builtInLocksEnabled",
            "builtInLocks.vaultDoorMetal",
            "builtInLocks.netheriteDoorMetal",
            "builtInLocks.vaultHatchMetal",
            "builtInLocks.builtInStartsLocked",
            "builtInLocks.vaultDoorSeconds",
            "gateLevers.gateLeversEnabled",
            "gateLevers.gateLeverRange",
            "switches.keyholesEnabled",
            "switches.keyholePulseTicks",
            "switches.keyholeLatchEnabled",
            "switches.keyholePickingEnabled",
            "alarms.alarmsEnabled",
            "alarms.alarmRadius",
            "alarms.alarmVolume",
            "alarms.alarmCooldownTicks",
            "alarms.alarmDoorbellRadius",
            "alarms.alarmOnGiveUp",
            "locksmith.locksmithEnabled",
            "locksmith.locksmithShopsEnabled",
            "locksmith.keyCopyEnabled",
            "locksmith.keyCopyEmeralds",
            "vaults.vaultsEnabled",
            "vaults.waystationEnabled",
            "vaults.customsHouseEnabled",
            "vaults.mintEnabled",
            "vaults.bankEnabled",
            "vaults.deepReserveEnabled",
            "vaults.blackTreasuryEnabled",
            "vaults.vaultRarity",
            "vaults.waystationRarity",
            "vaults.customsHouseRarity",
            "vaults.mintRarity",
            "vaults.bankRarity",
            "vaults.deepReserveRarity",
            "vaults.blackTreasuryRarity",
            "vaults.heatStirring",
            "vaults.heatAlarm",
            "vaults.heatFailsafe",
            "vaults.heatResetMinutes",
            "vaults.disconnectHoldMinutes",
            "vaults.sealsPerReserve",
            "vaults.heatGain",
            "vaults.heatCooling",
            "vaults.enemyScale",
            "vaults.failsafesEnabled",
            "vaults.failsafeWarningSeconds",
            "vaults.failsafeLavaDestroysItems",
            "vaults.rearmDays",
            "vaults.perPlayerLoot",
            "vaults.vaultLootScale",
            "vaults.drillEnabled",
            "vaults.drillSeconds",
            "vaults.sealsRequired",
            "vaults.deedsEnabled",
            "vaults.deedChance",
            "vaults.skeletonKeyEnabled",
            "fence.fenceEnabled",
            "fence.hideoutChance",
            "fence.fencePriceScale",
            "fence.stolenOnly",
            "heists.crewMaxSize",
            "heists.suspicionGain",
            "heists.noticeSpeed",
            "heists.awarenessIndicators",
            "heists.markSeconds",
            "heists.interiorRerollEnabled",
            "heists.planBonus",
            "heists.downedEnabled",
            "heists.crewShareScale.1",
            "heists.crewShareScale.2",
            "heists.crewShareScale.3",
            "heists.crewShareScale.4",
            "heists.crewShareScale.5",
            "guns.gunDamage",
            "guns.explosivesBreakBlocks",
            "guns.explosivesBreakBlocksInWard",
            "wanted.wantedEnabled",
            "wanted.bountyPartiesEnabled",
            "wanted.wantedDecayDays",
            "wanted.bountyIntervalMinutes",
            "gore.dismembermentEnabled",
            "gore.playersCanBeMaimed",
            "jobs.villageChestsOwned",
            "jobs.grudgeFadePerDay",
            "skills.skillsEnabled",
            "skills.skillXpScale"),
        ServerConfigOptions.all().stream().map(ConfigOption::id).collect(Collectors.toSet()));
  }

  @Test
  @DisplayName("every rejection an option gives has English text to give it with")
  void everyRejectionHasEnglishText() {
    for (final String key :
        List.of(
            BooleanOption.NOT_A_FLAG_KEY,
            IntOption.NOT_A_NUMBER_KEY,
            IntOption.AT_LEAST_KEY,
            IntOption.BETWEEN_KEY)) {
      assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
    }
  }
}
