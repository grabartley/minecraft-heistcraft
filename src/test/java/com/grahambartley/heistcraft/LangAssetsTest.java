package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LangAssetsTest {

  private static final Path LANG = Path.of("src/main/resources/assets/heistcraft/lang");
  private static final String ENGLISH = "en_us.json";
  private static final Pattern MARK = Pattern.compile("%(?:\\d+\\$)?s|%%|\\n|§.");

  static List<Path> translations() throws IOException {
    try (Stream<Path> files = Files.list(LANG)) {
      return files
          .filter(file -> file.getFileName().toString().endsWith(".json"))
          .filter(file -> !file.getFileName().toString().equals(ENGLISH))
          .sorted()
          .toList();
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("translations")
  @DisplayName("every shipped language has exactly the English keys")
  void hasExactlyTheEnglishKeys(final Path translation) throws IOException {
    assertEquals(EnglishText.shipped().keySet(), read(translation).keySet());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("translations")
  @DisplayName("every line keeps the placeholders and line breaks of its English line")
  void keepsPlaceholdersAndLineBreaks(final Path translation) throws IOException {
    final JsonObject english = EnglishText.shipped();
    final JsonObject other = read(translation);
    for (final String key : english.keySet()) {
      if (other.has(key)) {
        assertEquals(
            marks(english.get(key).getAsString()),
            marks(other.get(key).getAsString()),
            translation.getFileName() + " " + key);
        assertFalse(other.get(key).getAsString().isBlank(), translation.getFileName() + " " + key);
      }
    }
  }

  @Test
  @DisplayName("every setting has a label and a description")
  void describesEverySetting() {
    assertEquals(
        List.of(),
        List.copyOf(HeistCraftConfig.SPEC.missingLangKeys(EnglishText.shipped().keySet())));
  }

  private static List<String> marks(final String text) {
    final List<String> found = new ArrayList<>();
    final Matcher matcher = MARK.matcher(text);
    while (matcher.find()) {
      found.add(matcher.group().replaceAll("\\d+\\$", ""));
    }
    return found;
  }

  private static JsonObject read(final Path translation) throws IOException {
    return JsonParser.parseString(Files.readString(translation, StandardCharsets.UTF_8))
        .getAsJsonObject();
  }
}
