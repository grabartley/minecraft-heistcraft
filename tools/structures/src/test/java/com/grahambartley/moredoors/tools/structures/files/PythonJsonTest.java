package com.grahambartley.moredoors.tools.structures.files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PythonJsonTest {

  @Test
  void indentsNestedObjectsAndArraysByTwoSpaces() {
    final Map<String, Object> inner = new LinkedHashMap<>();
    inner.put("y", 1);
    final Map<String, Object> root = new LinkedHashMap<>();
    root.put("a", List.of(1, "b"));
    root.put("o", inner);
    root.put("f", 0.5);
    root.put("t", true);
    assertEquals(
        "{\n  \"a\": [\n    1,\n    \"b\"\n  ],\n  \"o\": {\n    \"y\": 1\n  },\n  \"f\": 0.5,\n"
            + "  \"t\": true\n}",
        PythonJson.dump(root));
  }

  @Test
  void writesEmptyContainersOnOneLine() {
    final Map<String, Object> root = new LinkedHashMap<>();
    root.put("l", new ArrayList<>());
    root.put("m", new LinkedHashMap<>());
    assertEquals("{\n  \"l\": [],\n  \"m\": {}\n}", PythonJson.dump(root));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"plain|\"plain\"", "café|\"caf\\u00e9\"", "a\"b|\"a\\\"b\"", "a\\b|\"a\\\\b\""})
  void escapesStringsLikeEnsureAscii(final String text, final String json) {
    assertEquals(json, PythonJson.dump(text));
  }

  @Test
  void escapesControlCharacters() {
    assertEquals("\"\\n\\t\\u0001\"", PythonJson.dump("\n\t\u0001"));
  }

  @Test
  void writesNullAsNull() {
    final List<Object> list = new ArrayList<>();
    list.add(null);
    assertEquals("[\n  null\n]", PythonJson.dump(list));
  }

  @Test
  void rejectsValuesJsonCannotHold() {
    assertThrows(IllegalArgumentException.class, () -> PythonJson.dump(new Object()));
  }
}
