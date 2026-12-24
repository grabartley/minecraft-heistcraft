package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigJsonSectionsTest {

  private static Stream<Arguments> sections() {
    return Stream.of(
        Arguments.of(
            ConfigJsonSections.MULTI_BLOCK,
            HeistCraftConfig.DEFAULT.withMultiBlock(new MultiBlockConfig(2, 3, 1, 2, false))),
        Arguments.of(
            ConfigJsonSections.SLIDING_DOORS,
            HeistCraftConfig.DEFAULT.withSlidingDoors(
                new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 7)))),
        Arguments.of(
            ConfigJsonSections.LOCKS,
            HeistCraftConfig.DEFAULT.withLocks(
                new LockConfig(
                    false,
                    false,
                    3,
                    false,
                    new PickingConfig(new PickDurations(1, 2, 3, 4), true)))),
        Arguments.of(
            ConfigJsonSections.KNOCKING,
            HeistCraftConfig.DEFAULT.withKnocking(
                new KnockingConfig(
                    new KnockConfig(false, 3, 25), new DoorbellConfig(true, 60, 90, 0)))),
        Arguments.of(
            ConfigJsonSections.ADVANCEMENTS,
            HeistCraftConfig.DEFAULT.withAdvancements(new AdvancementConfig(0, 1000))),
        Arguments.of(
            ConfigJsonSections.LOOT,
            HeistCraftConfig.DEFAULT.withLoot(new LootConfig(false, 7, true, false))),
        Arguments.of(
            ConfigJsonSections.CAMOUFLAGE,
            HeistCraftConfig.DEFAULT.withCamouflage(new CamouflageConfig(false, false, false))),
        Arguments.of(
            ConfigJsonSections.HATCHES,
            HeistCraftConfig.DEFAULT.withHatches(
                HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false))),
        Arguments.of(
            ConfigJsonSections.BUILT_IN_LOCKS,
            HeistCraftConfig.DEFAULT.withBuiltInLocks(
                new BuiltInLockConfig(
                    false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9))),
        Arguments.of(
            ConfigJsonSections.GATE_LEVERS,
            HeistCraftConfig.DEFAULT.withGateLevers(new GateLeverConfig(false, 24))),
        Arguments.of(
            ConfigJsonSections.SWITCHES,
            HeistCraftConfig.DEFAULT.withSwitches(new SwitchConfig(false, 40, false, false))),
        Arguments.of(
            ConfigJsonSections.ALARMS,
            HeistCraftConfig.DEFAULT.withAlarms(new AlarmConfig(false, 12, 60, 400, 0, false))),
        Arguments.of(
            ConfigJsonSections.LOCKSMITH,
            HeistCraftConfig.DEFAULT.withLocksmith(new LocksmithConfig(false, false, false, 4))),
        Arguments.of(
            ConfigJsonSections.HEISTS,
            HeistCraftConfig.DEFAULT.withHeists(
                new HeistConfig(
                    7,
                    250,
                    150,
                    false,
                    45,
                    false,
                    25,
                    new CrewShares(List.of(90, 80, 70, 60, 20)),
                    false))),
        Arguments.of(
            ConfigJsonSections.GUNS,
            HeistCraftConfig.DEFAULT.withGuns(new GunConfig(250, false, true))),
        Arguments.of(
            ConfigJsonSections.WANTED,
            HeistCraftConfig.DEFAULT.withWanted(new WantedConfig(false, false, 9, 45))),
        Arguments.of(
            ConfigJsonSections.GORE,
            HeistCraftConfig.DEFAULT.withGore(new GoreConfig(false, false))),
        Arguments.of(
            ConfigJsonSections.JOBS, HeistCraftConfig.DEFAULT.withJobs(new JobConfig(false, 35))),
        Arguments.of(
            ConfigJsonSections.SKILLS,
            HeistCraftConfig.DEFAULT.withSkills(new SkillConfig(false, 250))));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("a section reads back exactly what it wrote")
  void roundTrips(final ConfigJsonSection<?> section, final HeistCraftConfig config) {
    final JsonObject root = new JsonObject();

    section.writeTo(root, config);

    assertEquals(config, section.readFrom(root, HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("a metal this version has never heard of falls back to the default")
  void anUnknownMetalFallsBack() {
    final JsonObject root =
        JsonParser.parseString("{\"builtInLocks\":{\"vaultDoorMetal\":\"mithril\"}}")
            .getAsJsonObject();

    assertEquals(
        HeistCraftConfig.DEFAULT,
        ConfigJsonSections.BUILT_IN_LOCKS.readFrom(root, HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("a saved config from before the section existed reads as the section's defaults")
  void aMissingSectionIsTheDefault(final ConfigJsonSection<?> section) {
    assertEquals(
        HeistCraftConfig.DEFAULT, section.readFrom(new JsonObject(), HeistCraftConfig.DEFAULT));
  }
}
