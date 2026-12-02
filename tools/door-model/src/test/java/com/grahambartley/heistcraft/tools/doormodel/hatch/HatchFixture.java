package com.grahambartley.heistcraft.tools.doormodel.hatch;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class HatchFixture {

  static final String PANEL = cube("panel", "[0,0,0]", "[48,3,48]", "");
  static final String KNOB = cube("knob", "[20,3,4]", "[28,5,12]", "");
  static final String SOLO = cube("solo", "[64,0,64]", "[80,3,80]", "");
  static final String STRIP = cube("strip", "[10,0,60]", "[20,1,70]", "");
  static final String HIDDEN = cube("hidden", "[0,0,0]", "[16,16,16]", ",\"visibility\":false");
  static final String MARKER = cube("marker", "[0,0,0]", "[1,1,1]", ",\"type\":\"locator\"");
  static final String ROT =
      cube("rot", "[6,3,6]", "[10,4,10]", ",\"rotation\":[0,45,0],\"origin\":[8,4,8]");
  static final String RAIL = cube("rail #rail", "[96,0,0]", "[98,16,2]", "");
  static final String HANDLE = cube("pull #handle", "[112,0,0]", "[114,2,4]", "");
  static final String ITEM = cube("badge #item", "[128,0,0]", "[130,2,2]", "");

  static final List<String> ALL =
      List.of(PANEL, KNOB, SOLO, STRIP, HIDDEN, MARKER, ROT, RAIL, HANDLE, ITEM);

  private HatchFixture() {}

  static String cube(final String name, final String from, final String to, final String extra) {
    final String faces =
        List.of("north", "east", "south", "west", "up", "down").stream()
            .map(f -> "\"" + f + "\":{\"uv\":[0,0,16,16],\"texture\":0}")
            .collect(Collectors.joining(","));
    return "{\"name\":\""
        + name
        + "\",\"from\":"
        + from
        + ",\"to\":"
        + to
        + ",\"faces\":{"
        + faces
        + "}"
        + extra
        + "}";
  }

  @SuppressWarnings("unchecked")
  static Project project(final List<String> cubes) {
    return Project.of(
        (Map<String, Object>)
            JsonReader.parse(
                "{\"resolution\":{\"width\":16,\"height\":16},"
                    + "\"textures\":[{\"name\":\"oak.png\",\"width\":16,\"height\":16}],"
                    + "\"elements\":["
                    + String.join(",", cubes)
                    + "]}"));
  }
}
