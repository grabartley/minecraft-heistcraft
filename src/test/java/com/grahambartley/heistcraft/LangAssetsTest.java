package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.command.OptionSectionCommands;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LangAssetsTest {

  private static final Path LANG = Path.of("src/main/resources/assets/heistcraft/lang");
  private static final Pattern MARK = Pattern.compile("%(?:\\d+\\$)?s|%%|\\n");

  static Stream<String> languages() {
    return Stream.of("de_de", "es_es", "fr_fr", "pt_br", "ru_ru", "zh_cn");
  }

  static Stream<String> sections() {
    return ServerConfigOptions.sections().stream().map(ConfigSection::id);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("languages")
  @DisplayName("every shipped language has exactly the English keys")
  void hasExactlyTheEnglishKeys(final String language) throws IOException {
    assertEquals(read("en_us").keySet(), read(language).keySet());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("languages")
  @DisplayName("every line keeps the placeholders and line breaks of its English line")
  void keepsPlaceholdersAndLineBreaks(final String language) throws IOException {
    final JsonObject english = read("en_us");
    final JsonObject other = read(language);
    for (final String key : english.keySet()) {
      if (other.has(key)) {
        assertEquals(
            marks(english.get(key).getAsString()),
            marks(other.get(key).getAsString()),
            language + " " + key);
        assertFalse(other.get(key).getAsString().isBlank(), language + " " + key);
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("sections")
  @DisplayName("every settings section has its line of the status command in English")
  void everySectionHasItsStatusLine(final String section) throws IOException {
    final String key = OptionSectionCommands.STATUS_PREFIX + section;
    assertTrue(read("en_us").has(key), key);
  }

  private static List<String> marks(final String text) {
    final List<String> found = new ArrayList<>();
    final Matcher matcher = MARK.matcher(text);
    while (matcher.find()) {
      found.add(matcher.group().replaceAll("\\d+\\$", ""));
    }
    return found;
  }

  private static JsonObject read(final String language) throws IOException {
    return JsonParser.parseString(
            Files.readString(LANG.resolve(language + ".json"), StandardCharsets.UTF_8))
        .getAsJsonObject();
  }
}
