package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.util.ArrayList;
import java.util.Arrays;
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

  @TempDir Path folder;

  static Stream<RecordComponent> sections() {
    return Arrays.stream(HeistCraftConfig.class.getRecordComponents());
  }

  static Stream<Arguments> savedOptions() {
    return changedFile().entrySet().stream()
        .flatMap(
            section ->
                section.getValue().getAsJsonObject().keySet().stream()
                    .map(key -> Arguments.of(section.getKey(), key)));
  }

  @ParameterizedTest
  @MethodSource("sections")
  @DisplayName("every option of a section loads the value a server saved for it")
  void everySavedValueLoads(final RecordComponent section) throws IOException {
    final Map<String, String> loaded = options(section, load(changedFile()));
    final List<String> saved = new ArrayList<>();
    collect(changedFile().get(section.getName()), saved);

    assertEquals(saved.stream().sorted().toList(), loaded.values().stream().sorted().toList());
    options(section, HeistCraftConfig.DEFAULT)
        .forEach((option, value) -> assertNotEquals(value, loaded.get(option), option));
  }

  @ParameterizedTest(name = "{0}.{1}")
  @MethodSource("savedOptions")
  @DisplayName("an option left out of the file is the only one to use its default")
  void aMissingOptionUsesItsDefault(final String section, final String key) throws IOException {
    final JsonObject file = changedFile();
    final List<String> removed = new ArrayList<>();
    collect(file.getAsJsonObject(section).remove(key), removed);

    final Map<String, String> everyOption = options(load(changedFile()));
    final Map<String, String> loaded = options(load(file));
    final Map<String, String> defaults = options(HeistCraftConfig.DEFAULT);
    final List<String> moved =
        loaded.keySet().stream()
            .filter(option -> !loaded.get(option).equals(everyOption.get(option)))
            .toList();

    assertEquals(
        removed.stream().sorted().toList(), moved.stream().map(everyOption::get).sorted().toList());
    moved.forEach(option -> assertEquals(defaults.get(option), loaded.get(option), option));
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

  private static void collect(final JsonElement saved, final List<String> values) {
    if (saved instanceof JsonObject object) {
      object.asMap().values().forEach(value -> collect(value, values));
    } else if (saved.isJsonArray()) {
      saved.getAsJsonArray().forEach(value -> collect(value, values));
    } else {
      values.add(saved.getAsString());
    }
  }

  private static Map<String, String> options(final HeistCraftConfig config) {
    final Map<String, String> found = new TreeMap<>();
    collect("", config, found);
    return found;
  }

  private static Map<String, String> options(
      final RecordComponent section, final HeistCraftConfig config) {
    final Map<String, String> found = new TreeMap<>();
    collect(section.getName(), read(section, config), found);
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
          collect(path + "." + index, values.get(index), found);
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
