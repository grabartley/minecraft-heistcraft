package com.grahambartley.heistcraft.tools.doormodel.cli;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Args {

  private final String command;
  private final Map<String, String> values;

  private Args(final String command, final Map<String, String> values) {
    this.command = command;
    this.values = values;
  }

  public static Args parse(final String... argv) {
    if (argv.length == 0) {
      throw new UsageException("Name a command.");
    }
    final Map<String, String> values = new LinkedHashMap<>();
    for (int i = 1; i < argv.length; i++) {
      final String arg = argv[i];
      if (!arg.startsWith("--")) {
        throw new UsageException("Expected an option starting with --, got " + arg);
      }
      final String key = arg.substring(2);
      if (i + 1 < argv.length && !argv[i + 1].startsWith("--")) {
        values.put(key, argv[++i]);
      } else {
        values.put(key, "true");
      }
    }
    return new Args(argv[0], values);
  }

  public String command() {
    return command;
  }

  public String required(final String key, final String example) {
    final String value = values.get(key);
    if (value == null) {
      throw new UsageException("Missing -P" + key + ". For example: -P" + key + "=" + example);
    }
    if (value.isBlank()) {
      throw new UsageException(
          "-P" + key + " needs a value. For example: -P" + key + "=" + example);
    }
    return value;
  }

  public boolean given(final String key) {
    return values.containsKey(key);
  }

  public String flagOrValue(final String key, final String fallback) {
    final String value = values.get(key);
    if (value == null) {
      return fallback;
    }
    return value.isBlank() ? "true" : value;
  }

  public String optional(final String key, final String fallback) {
    final String value = value(key);
    return value == null ? fallback : value;
  }

  public boolean flag(final String key) {
    final String value = values.get(key);
    if (value == null || value.equals("false")) {
      return false;
    }
    if (value.isBlank() || value.equals("true")) {
      return true;
    }
    throw new UsageException("-P" + key + " takes true or false, not " + value);
  }

  public int number(final String key, final int fallback) {
    final String value = value(key);
    if (value == null) {
      return fallback;
    }
    try {
      return Integer.parseInt(value);
    } catch (final NumberFormatException e) {
      throw new UsageException("-P" + key + " takes a whole number, not " + value);
    }
  }

  public double decimal(final String key, final double fallback) {
    final String value = value(key);
    if (value == null) {
      return fallback;
    }
    try {
      return Double.parseDouble(value);
    } catch (final NumberFormatException e) {
      throw new UsageException("-P" + key + " takes a number, not " + value);
    }
  }

  private String value(final String key) {
    final String value = values.get(key);
    if (value != null && value.isBlank()) {
      throw new UsageException("-P" + key + " needs a value.");
    }
    return value;
  }
}
