package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorSlicerTest {

  private static final String SWING =
      """
      {"textures":[{"name":"block/oak.png"}],"elements":[
        {"name":"stile","from":[0,0,0],"to":[3,48,4],"faces":{
          "north":{"uv":[0,0,3,16],"texture":0},"west":{"uv":[0,0,4,16],"texture":0}}}]}""";

  @TempDir Path assets;

  @SuppressWarnings("unchecked")
  private static Project project(final String text) {
    return Project.of((Map<String, Object>) JsonReader.parse(text));
  }

  private static String compact(final String text) {
    return text.replaceAll("\\s", "") + "\n";
  }

  private String read(final String file) throws IOException {
    return Files.readString(assets.resolve("models/block").resolve(file));
  }

  private List<String> written() throws IOException {
    try (Stream<Path> files = Files.list(assets.resolve("models/block"))) {
      return files.map(p -> p.getFileName().toString()).sorted().toList();
    }
  }

  private static List<String> names(final String style) {
    final List<String> names = new ArrayList<>();
    for (final String seg : List.of("bottom", "middle", "top")) {
      for (final String col : List.of("first", "inner", "last", "only")) {
        for (final String suffix : List.of("_left", "_left_open", "_right", "_right_open")) {
          names.add(style + "_" + seg + "_" + col + suffix + ".json");
        }
      }
    }
    return names.stream().sorted().toList();
  }

  static Stream<Arguments> models() {
    return Stream.of(
        Arguments.of(
            "saloon_door_bottom_first_left.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/jungle_planks","particle":"minecraft:block/jungle_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[0,0,16,16],"texture":"#panel"},
                "east":{"uv":[16,0,0,16],"texture":"#panel"},
                "north":{"uv":[3,0,0,16],"texture":"#panel"},
                "south":{"uv":[0,0,3,16],"texture":"#panel"},
                "down":{"uv":[16,13,0,16],"texture":"#panel","cullface":"down"}}},
              {"from":[0,0,0],"to":[3,16,4],"faces":{
                "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
                "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "saloon_door_bottom_first_right.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/jungle_planks","particle":"minecraft:block/jungle_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[16,0,0,16],"texture":"#panel"},
                "east":{"uv":[0,0,16,16],"texture":"#panel"},
                "south":{"uv":[0,0,3,16],"texture":"#panel"},
                "north":{"uv":[3,0,0,16],"texture":"#panel"},
                "down":{"uv":[16,16,0,13],"texture":"#panel","cullface":"down"}}},
              {"from":[0,0,12],"to":[3,16,16],"faces":{
                "south":{"uv":[3,10.6667,0,16],"texture":"#t0"},
                "west":{"uv":[4,10.6667,0,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "saloon_door_middle_inner_left.json",
            """
            {"ambientocclusion":false,"textures":{
              "panel":"minecraft:block/jungle_planks","particle":"minecraft:block/jungle_planks"},
             "elements":[{"from":[0,0,0],"to":[3,16,16],"faces":{
              "west":{"uv":[0,0,16,16],"texture":"#panel"},
              "east":{"uv":[16,0,0,16],"texture":"#panel"},
              "north":{"uv":[3,0,0,16],"texture":"#panel"},
              "south":{"uv":[0,0,3,16],"texture":"#panel"}}}]}"""),
        Arguments.of(
            "saloon_door_top_only_left.json",
            """
            {"ambientocclusion":false,"textures":{
              "panel":"minecraft:block/jungle_planks","particle":"minecraft:block/jungle_planks"},
             "elements":[{"from":[0,0,0],"to":[3,16,16],"faces":{
              "west":{"uv":[0,0,16,16],"texture":"#panel"},
              "east":{"uv":[16,0,0,16],"texture":"#panel"},
              "north":{"uv":[3,0,0,16],"texture":"#panel"},
              "south":{"uv":[0,0,3,16],"texture":"#panel"},
              "up":{"uv":[16,13,0,16],"texture":"#panel","cullface":"up"}}}]}"""),
        Arguments.of(
            "saloon_door_bottom_last_left_open.json",
            "{\"parent\":\"heistcraft:block/saloon_door_bottom_last_right\"}"),
        Arguments.of(
            "saloon_door_bottom_last_right_open.json",
            "{\"parent\":\"heistcraft:block/saloon_door_bottom_last_left\"}"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  void writesEachCellBehindItsStyleAsPanel(final String file, final String expected)
      throws IOException {
    DoorSlicer.slice("saloon_door", project(SWING), assets);
    assertEquals(compact(expected), read(file));
  }

  @Test
  void writesFourModelsForEveryCellAndCountsThem() throws IOException {
    assertEquals(48, DoorSlicer.slice("vault_door", project(SWING), assets));
    assertEquals(names("vault_door"), written());
  }

  @Test
  void leavesTheProjectUntouched() {
    final Project project = project(SWING);
    DoorSlicer.slice("vault_door", project, assets);
    assertEquals(JsonReader.parse(SWING), project.data());
  }

  @Test
  void refusesAStyleWithNoPanel() {
    assertEquals(
        "No panel material for test_door",
        assertThrows(
                IllegalArgumentException.class,
                () -> DoorSlicer.slice("test_door", project(SWING), assets))
            .getMessage());
  }

  @Test
  void failsWhenTheAssetsFolderCannotBeWritten() throws IOException {
    Files.writeString(assets.resolve("models"), "");
    assertThrows(
        UncheckedIOException.class, () -> DoorSlicer.slice("vault_door", project(SWING), assets));
  }
}
