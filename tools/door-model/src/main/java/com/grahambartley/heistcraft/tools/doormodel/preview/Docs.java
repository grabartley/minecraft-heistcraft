package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class Docs {

  private Docs() {}

  @SuppressWarnings("unchecked")
  public static Map<String, Object> map(final Object value) {
    return (Map<String, Object>) value;
  }

  @SuppressWarnings("unchecked")
  public static List<Object> list(final Object value) {
    return (List<Object>) value;
  }

  public static List<Object> numbers(final Object... values) {
    return new ArrayList<>(Arrays.asList(values));
  }
}
