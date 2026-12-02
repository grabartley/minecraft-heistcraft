package com.grahambartley.heistcraft.tools.structures.decor;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public final class LoreKeys {

  private LoreKeys() {}

  public static List<String> missing(final Collection<String> used, final Path langFile) {
    final Set<String> known = translations(langFile);
    return used.stream().filter(key -> !known.contains(key)).distinct().sorted().toList();
  }

  private static Set<String> translations(final Path langFile) {
    try (Reader reader = Files.newBufferedReader(langFile, StandardCharsets.UTF_8)) {
      return JsonParser.parseReader(reader).getAsJsonObject().keySet();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
