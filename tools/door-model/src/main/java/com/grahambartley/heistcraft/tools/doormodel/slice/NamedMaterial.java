package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public sealed interface NamedMaterial {

  List<String> SWATCHES =
      List.of("iron", "darkiron", "gold", "copper", "brass", "bronze", "netherite");
  List<String> KINDS = List.of("bevel", "flat", "stud", "rough");
  String HARDWARE = "heistcraft:block/door_hardware";
  String DYED = "*";
  long DYE_TINT = 0;

  Pattern WINDOW = Pattern.compile("(.*)\\[([\\d.]+),([\\d.]+),([\\d.]+),([\\d.]+)\\](\\^?)");

  record Window(String texture, double[] area, boolean sampled) implements NamedMaterial {}

  record Whole(String texture, boolean turned, boolean dyed) implements NamedMaterial {}

  record Swatch(int metal, int kind) implements NamedMaterial {}

  static NamedMaterial parse(final String name) {
    if (!name.startsWith("@")) {
      return null;
    }
    String tag = name.substring(1).split("#", -1)[0].strip();
    final Matcher window = WINDOW.matcher(tag);
    if (window.matches()) {
      final String texture = window.group(1);
      final double[] area = new double[4];
      for (int i = 0; i < 4; i++) {
        area[i] = Double.parseDouble(window.group(i + 2));
      }
      final String namespace = texture.startsWith("v:") ? "minecraft:" : "heistcraft:";
      return new Window(namespace + texture.substring(2), area, window.group(6).equals("^"));
    }
    final boolean dyed = tag.endsWith(DYED);
    if (dyed) {
      tag = tag.substring(0, tag.length() - 1);
    }
    final boolean turned = tag.endsWith("~");
    if (turned) {
      tag = tag.substring(0, tag.length() - 1);
    }
    if (tag.contains(DYED)) {
      throw new IllegalArgumentException("A dyed material puts its * after any ~: " + name);
    }
    if (tag.startsWith("v:")) {
      return new Whole("minecraft:" + tag.substring(2), turned, dyed);
    }
    if (tag.startsWith("m:")) {
      return new Whole("heistcraft:" + tag.substring(2), turned, dyed);
    }
    final String[] parts = tag.split("\\.", -1);
    if (parts.length != 2 || !SWATCHES.contains(parts[0]) || !KINDS.contains(parts[1])) {
      throw new IllegalArgumentException("Not a hardware swatch: " + name);
    }
    return new Swatch(SWATCHES.indexOf(parts[0]), KINDS.indexOf(parts[1]));
  }
}
