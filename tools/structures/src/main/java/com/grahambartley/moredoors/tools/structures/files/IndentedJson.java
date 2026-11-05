package com.grahambartley.moredoors.tools.structures.files;

import java.util.List;
import java.util.Map;

public final class IndentedJson {

  private static final String INDENT = "  ";

  private IndentedJson() {}

  public static String dump(final Object value) {
    final StringBuilder out = new StringBuilder();
    write(out, value, "");
    return out.toString();
  }

  private static void write(final StringBuilder out, final Object value, final String indent) {
    switch (value) {
      case null -> out.append("null");
      case Map<?, ?> map -> object(out, map, indent);
      case List<?> list -> array(out, list, indent);
      case String text -> string(out, text);
      case Boolean flag -> out.append(flag ? "true" : "false");
      case Double number -> out.append(ShortestFloat.repr(number));
      case Float number -> out.append(ShortestFloat.repr(number.doubleValue()));
      case Integer number -> out.append(number);
      case Long number -> out.append(number);
      default -> throw new IllegalArgumentException("Not a JSON value: " + value);
    }
  }

  private static void object(final StringBuilder out, final Map<?, ?> map, final String indent) {
    if (map.isEmpty()) {
      out.append("{}");
      return;
    }
    final String inner = indent + INDENT;
    out.append("{\n");
    boolean first = true;
    for (final Map.Entry<?, ?> entry : map.entrySet()) {
      if (!first) {
        out.append(",\n");
      }
      first = false;
      out.append(inner);
      string(out, (String) entry.getKey());
      out.append(": ");
      write(out, entry.getValue(), inner);
    }
    out.append('\n').append(indent).append('}');
  }

  private static void array(final StringBuilder out, final List<?> list, final String indent) {
    if (list.isEmpty()) {
      out.append("[]");
      return;
    }
    final String inner = indent + INDENT;
    out.append("[\n");
    for (int i = 0; i < list.size(); i++) {
      if (i > 0) {
        out.append(",\n");
      }
      out.append(inner);
      write(out, list.get(i), inner);
    }
    out.append('\n').append(indent).append(']');
  }

  private static void string(final StringBuilder out, final String text) {
    out.append('"');
    for (int i = 0; i < text.length(); i++) {
      final char c = text.charAt(i);
      switch (c) {
        case '"' -> out.append("\\\"");
        case '\\' -> out.append("\\\\");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        case '\b' -> out.append("\\b");
        case '\f' -> out.append("\\f");
        default -> {
          if (c < 0x20 || c > 0x7e) {
            out.append(String.format("\\u%04x", (int) c));
          } else {
            out.append(c);
          }
        }
      }
    }
    out.append('"');
  }
}
