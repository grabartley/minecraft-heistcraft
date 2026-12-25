package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.shared.config.api.ConfigFiles;
import com.grahambartley.shared.config.api.ConfigValues;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HeistCraftConfigTest {

  private static final String EVERY_VALUE_CHANGED = "/config/unversioned-server-config.json";

  private static final Map<String, String> FIELDS =
      Map.ofEntries(
          Map.entry("advancements.advancementGoalXp", "advancements.goalXp"),
          Map.entry("advancements.advancementChallengeXp", "advancements.challengeXp"),
          Map.entry("camouflage.camouflageCopiesTinted", "camouflage.copiesTinted"),
          Map.entry("camouflage.camouflageHidesLock", "camouflage.hidesLock"),
          Map.entry("camouflage.camouflagePickByHand", "camouflage.pickByHand"),
          Map.entry("heists.crewShareScale.1", "heists.crewShares.percents.1"),
          Map.entry("heists.crewShareScale.2", "heists.crewShares.percents.2"),
          Map.entry("heists.crewShareScale.3", "heists.crewShares.percents.3"),
          Map.entry("heists.crewShareScale.4", "heists.crewShares.percents.4"),
          Map.entry("heists.crewShareScale.5", "heists.crewShares.percents.5"),
          Map.entry("knocking.knockingEnabled", "knocking.knocks.enabled"),
          Map.entry("knocking.knockRadius", "knocking.knocks.radius"),
          Map.entry("knocking.knockVolume", "knocking.knocks.volume"),
          Map.entry("knocking.doorbellsEnabled", "knocking.doorbells.enabled"),
          Map.entry("knocking.doorbellRadius", "knocking.doorbells.radius"),
          Map.entry("knocking.doorbellVolume", "knocking.doorbells.volume"),
          Map.entry("knocking.doorbellCooldown", "knocking.doorbells.cooldownTicks"),
          Map.entry("locks.minigameEnabled", "locks.picking.minigameEnabled"),
          Map.entry("locks.pickDurations.gold", "locks.picking.durations.goldTicks"),
          Map.entry("locks.pickDurations.copper", "locks.picking.durations.copperTicks"),
          Map.entry("locks.pickDurations.iron", "locks.picking.durations.ironTicks"),
          Map.entry("locks.pickDurations.diamond", "locks.picking.durations.diamondTicks"),
          Map.entry("slidingDoors.automaticOpeningEnabled", "slidingDoors.automatic.enabled"),
          Map.entry(
              "slidingDoors.automaticDetectionDistance",
              "slidingDoors.automatic.detectionDistance"));

  @TempDir Path folder;

  static Stream<Arguments> savedOptions() {
    return saved(changedFile()).entrySet().stream()
        .map(option -> Arguments.of(option.getKey(), option.getValue()));
  }

  @Test
  @DisplayName("a file with every option changed fills every field")
  void everySavedValueLoads() throws IOException {
    final Map<String, String> expected = new TreeMap<>();
    saved(changedFile())
        .forEach((option, value) -> expected.put(field(option), value.getAsString()));

    assertEquals(expected, changedFields(load(changedFile())));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("savedOptions")
  @DisplayName("an option saved on its own changes its own field and no other")
  void aSavedOptionLoadsIntoItsOwnField(final String option, final JsonPrimitive value)
      throws IOException {
    assertEquals(
        Map.of(field(option), value.getAsString()), changedFields(load(only(option, value))));
  }

  @Test
  @DisplayName("a player's own saved settings load")
  void aPlayersSettingsLoad() throws IOException {
    save(
        "heistcraft/client-state.json",
        "{\"configScreenHintShown\": true, \"sirenLights\": false, \"heatHud\": false}");

    final ConfigValues settings = ConfigFiles.loadClient(HeistCraftConfig.SPEC, folder);

    assertEquals(false, settings.get(PlayerSettings.SHOW_SETTINGS_HINT));
    assertEquals(false, settings.get(PlayerSettings.SIREN_LIGHTS));
    assertEquals(false, settings.get(PlayerSettings.HEAT_HUD));
  }

  private HeistCraftConfig load(final JsonObject file) throws IOException {
    save("heistcraft/server-config.json", file.toString());
    return HeistCraftConfig.from(ConfigFiles.loadWorld(HeistCraftConfig.SPEC, folder));
  }

  private void save(final String name, final String text) throws IOException {
    final Path file = folder.resolve(name);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
  }

  private static JsonObject changedFile() {
    try (InputStream file = HeistCraftConfigTest.class.getResourceAsStream(EVERY_VALUE_CHANGED)) {
      return JsonParser.parseString(new String(file.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static JsonObject only(final String option, final JsonPrimitive value) {
    JsonElement nested = value;
    for (final String key : List.of(option.split("\\.")).reversed()) {
      final JsonObject parent = new JsonObject();
      parent.add(key, nested);
      nested = parent;
    }
    return nested.getAsJsonObject();
  }

  private static String field(final String option) {
    return FIELDS.getOrDefault(option, option);
  }

  private static Map<String, JsonPrimitive> saved(final JsonObject file) {
    final Map<String, JsonPrimitive> found = new TreeMap<>();
    file.asMap().forEach((section, options) -> collect(section, options, found));
    return found;
  }

  private static void collect(
      final String path, final JsonElement saved, final Map<String, JsonPrimitive> found) {
    switch (saved) {
      case final JsonObject section ->
          section.asMap().forEach((key, value) -> collect(path + "." + key, value, found));
      case final JsonArray values -> {
        for (int index = 0; index < values.size(); index++) {
          collect(path + "." + (index + 1), values.get(index), found);
        }
      }
      default -> found.put(path, saved.getAsJsonPrimitive());
    }
  }

  private static Map<String, String> changedFields(final HeistCraftConfig config) {
    final Map<String, String> changed = fields(config);
    fields(HeistCraftConfig.DEFAULT).forEach(changed::remove);
    return changed;
  }

  private static Map<String, String> fields(final HeistCraftConfig config) {
    final Map<String, String> found = new TreeMap<>();
    for (final RecordComponent section : HeistCraftConfig.class.getRecordComponents()) {
      collect(section.getName(), read(section, config), found);
    }
    return found;
  }

  private static void collect(
      final String path, final Object value, final Map<String, String> found) {
    switch (value) {
      case final Record section -> {
        for (final RecordComponent part : section.getClass().getRecordComponents()) {
          collect(path + "." + part.getName(), read(part, section), found);
        }
      }
      case final List<?> values -> {
        for (int index = 0; index < values.size(); index++) {
          collect(path + "." + (index + 1), values.get(index), found);
        }
      }
      case final LockMetal metal -> found.put(path, metal.metal());
      default -> found.put(path, value.toString());
    }
  }

  private static Object read(final RecordComponent part, final Record from) {
    try {
      return part.getAccessor().invoke(from);
    } catch (final ReflectiveOperationException e) {
      throw new IllegalStateException(part.toString(), e);
    }
  }
}
