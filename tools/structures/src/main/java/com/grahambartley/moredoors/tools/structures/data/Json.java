package com.grahambartley.moredoors.tools.structures.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Json {

  private Json() {}

  public static Map<String, Object> object(final Object... keysAndValues) {
    final Map<String, Object> object = new LinkedHashMap<>();
    for (int i = 0; i < keysAndValues.length; i += 2) {
      object.put((String) keysAndValues[i], keysAndValues[i + 1]);
    }
    return object;
  }

  public static List<Object> array(final Object... values) {
    return new ArrayList<>(Arrays.asList(values));
  }
}
