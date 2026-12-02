package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.advancement.criterion.Criterion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModCriteriaTest {

  private static final Path ADVANCEMENTS =
      Path.of("src/main/resources/data/heistcraft/advancement");
  private static final String OWN_TRIGGERS = "heistcraft:";
  private static final Map<String, Criterion<?>> CRITERIA =
      Map.of(
          "heistcraft:milestone", ModCriteria.MILESTONE,
          "heistcraft:door_placed", ModCriteria.DOOR_PLACED,
          "heistcraft:door_opened", ModCriteria.DOOR_OPENED,
          "heistcraft:lock_action", ModCriteria.LOCK_ACTION,
          "heistcraft:lock_picked", ModCriteria.LOCK_PICKED);

  private static Stream<Path> advancements() throws IOException {
    try (Stream<Path> files = Files.list(ADVANCEMENTS)) {
      final List<Path> found = files.filter(file -> file.toString().endsWith(".json")).toList();
      return found.stream();
    }
  }

  private static JsonObject read(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file)) {
      return JsonParser.parseReader(reader).getAsJsonObject();
    }
  }

  @ParameterizedTest
  @MethodSource("advancements")
  @DisplayName("every custom trigger in an advancement file decodes with its own criterion")
  void everyCustomTriggerDecodes(final Path file) throws IOException {
    for (final Map.Entry<String, JsonElement> criterion :
        read(file).getAsJsonObject("criteria").entrySet()) {
      final JsonObject body = criterion.getValue().getAsJsonObject();
      final String trigger = body.get("trigger").getAsString();
      if (trigger.startsWith(OWN_TRIGGERS)) {
        assertNotNull(CRITERIA.get(trigger), trigger + " is not a criterion of this mod");
        CRITERIA
            .get(trigger)
            .getConditionsCodec()
            .parse(JsonOps.INSTANCE, body.get("conditions"))
            .getOrThrow();
      }
    }
  }

  @ParameterizedTest
  @MethodSource("advancements")
  @DisplayName("every advancement has an English title and description")
  void everyAdvancementHasEnglishText(final Path file) throws IOException {
    final JsonObject display = read(file).getAsJsonObject("display");
    for (final String part : List.of("title", "description")) {
      final String key = display.getAsJsonObject(part).get("translate").getAsString();
      assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
    }
  }

  @ParameterizedTest
  @MethodSource("advancements")
  @DisplayName("every criterion an advancement defines is one it requires")
  void everyCriterionIsRequired(final Path file) throws IOException {
    final JsonObject advancement = read(file);
    final long required =
        advancement.getAsJsonArray("requirements").asList().stream()
            .flatMap(group -> group.getAsJsonArray().asList().stream())
            .count();

    assertEquals(advancement.getAsJsonObject("criteria").size(), required);
  }
}
