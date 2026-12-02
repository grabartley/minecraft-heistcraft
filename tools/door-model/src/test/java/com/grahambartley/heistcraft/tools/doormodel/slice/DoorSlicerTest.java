package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.DoorSlicer.Options;
import com.grahambartley.heistcraft.tools.doormodel.slice.DoorSlicer.Profile;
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

  private static final String PANEL =
      """
      {"textures":[{"name":"block/oak.png"}],"elements":[
        {"name":"tall","from":[0,0,0],"to":[3,46,2],"faces":{
          "north":{"uv":[0,0,3,16],"texture":0},"down":{"uv":[0,0,3,2],"texture":0}}},
        {"name":"low","from":[4,34,0],"to":[8,42,2],"faces":{
          "north":{"uv":[0,0,4,8],"texture":0},"down":{"uv":[0,0,4,2],"texture":0}}},
        {"name":"lip","from":[9,36,0],"to":[12,38,2],"faces":{
          "down":{"uv":[0,0,3,2],"texture":0}}}]}""";

  private static final Options DOOR = new Options(Profile.SWING, true, false, false, 0);
  private static final Options FRAMED = new Options(Profile.SWING, true, true, false, 0);
  private static final Options BARE = new Options(Profile.SWING, false, false, false, 0);
  private static final Options CULLED = new Options(Profile.SWING, true, false, true, 0);
  private static final Options SLIDING = new Options(Profile.PANEL, false, false, false, 0);
  private static final Options HEADED = new Options(Profile.PANEL, false, false, false, 0.25);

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

  private static List<String> names(final String style, final List<String> suffixes) {
    final List<String> names = new ArrayList<>();
    for (final String seg : List.of("bottom", "middle", "top")) {
      for (final String col : List.of("first", "inner", "last", "only")) {
        for (final String suffix : suffixes) {
          names.add(style + "_" + seg + "_" + col + suffix + ".json");
        }
      }
    }
    return names.stream().sorted().toList();
  }

  static Stream<Arguments> models() {
    return Stream.of(
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_middle_first_left.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/oak_planks","particle":"minecraft:block/oak_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[0,0,16,16],"texture":"#panel","rotation":90},
                "east":{"uv":[16,0,0,16],"texture":"#panel","rotation":90},
                "north":{"uv":[3,0,0,16],"texture":"#panel"},
                "south":{"uv":[0,0,3,16],"texture":"#panel"}}},
              {"from":[0,0,0],"to":[3,16,4],"faces":{
                "north":{"uv":[0,5.3333,3,10.6667],"texture":"#t0"},
                "west":{"uv":[0,5.3333,4,10.6667],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_middle_first_right.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/oak_planks","particle":"minecraft:block/oak_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[16,0,0,16],"texture":"#panel","rotation":90},
                "east":{"uv":[0,0,16,16],"texture":"#panel","rotation":90},
                "south":{"uv":[0,0,3,16],"texture":"#panel"},
                "north":{"uv":[3,0,0,16],"texture":"#panel"}}},
              {"from":[0,0,12],"to":[3,16,16],"faces":{
                "south":{"uv":[3,5.3333,0,10.6667],"texture":"#t0"},
                "west":{"uv":[4,5.3333,0,10.6667],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_top_only_left.json",
            """
            {"ambientocclusion":false,"textures":{
              "panel":"minecraft:block/oak_planks","particle":"minecraft:block/oak_planks"},
             "elements":[{"from":[0,0,0],"to":[3,16,16],"faces":{
              "west":{"uv":[0,0,16,16],"texture":"#panel","rotation":90},
              "east":{"uv":[16,0,0,16],"texture":"#panel","rotation":90},
              "north":{"uv":[3,0,0,16],"texture":"#panel"},
              "south":{"uv":[0,0,3,16],"texture":"#panel"},
              "up":{"uv":[16,13,0,16],"texture":"#panel","cullface":"up"}}}]}"""),
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_top_only_right.json",
            """
            {"ambientocclusion":false,"textures":{
              "panel":"minecraft:block/oak_planks","particle":"minecraft:block/oak_planks"},
             "elements":[{"from":[0,0,0],"to":[3,16,16],"faces":{
              "west":{"uv":[16,0,0,16],"texture":"#panel","rotation":90},
              "east":{"uv":[0,0,16,16],"texture":"#panel","rotation":90},
              "south":{"uv":[0,0,3,16],"texture":"#panel"},
              "north":{"uv":[3,0,0,16],"texture":"#panel"},
              "up":{"uv":[16,16,0,13],"texture":"#panel","cullface":"up"}}}]}"""),
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_bottom_last_left_open.json",
            "{\"parent\":\"heistcraft:block/dutch_door_bottom_last_right\"}"),
        Arguments.of(
            "dutch_door",
            DOOR,
            SWING,
            "dutch_door_bottom_last_right_open.json",
            "{\"parent\":\"heistcraft:block/dutch_door_bottom_last_left\"}"),
        Arguments.of(
            "test_door",
            FRAMED,
            SWING,
            "test_door_bottom_first_left.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"heistcraft:block/test_door_bottom_first",
              "particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[0,0,16,16],"texture":"#panel"},
                "east":{"uv":[16,0,0,16],"texture":"#panel"}}},
              {"from":[0,0,0],"to":[3,16,4],"faces":{
                "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
                "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "test_door",
            FRAMED,
            SWING,
            "test_door_bottom_first_right.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"heistcraft:block/test_door_bottom_first",
              "particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[
              {"from":[0,0,0],"to":[3,16,16],"faces":{
                "west":{"uv":[16,0,0,16],"texture":"#panel"},
                "east":{"uv":[0,0,16,16],"texture":"#panel"}}},
              {"from":[0,0,12],"to":[3,16,16],"faces":{
                "south":{"uv":[3,10.6667,0,16],"texture":"#t0"},
                "west":{"uv":[4,10.6667,0,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "test_door",
            BARE,
            SWING,
            "test_door_bottom_first_left.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[{"from":[0,0,0],"to":[3,16,4],"faces":{
              "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
              "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "test_door",
            BARE,
            SWING,
            "test_door_bottom_first_right.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[{"from":[0,0,12],"to":[3,16,16],"faces":{
              "south":{"uv":[3,10.6667,0,16],"texture":"#t0"},
              "west":{"uv":[4,10.6667,0,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "glass_door",
            CULLED,
            SWING,
            "glass_door_bottom_first_left.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/glass","particle":"minecraft:block/glass"},
             "elements":[
              {"from":[0,0,0],"to":[3,8,8],"faces":{
                "west":{"uv":[12,12,4,4],"texture":"#panel"},
                "east":{"uv":[4,4,12,12],"texture":"#panel"}}},
              {"from":[0,0,8],"to":[3,8,16],"faces":{
                "west":{"uv":[4,4,12,12],"texture":"#panel"},
                "east":{"uv":[12,12,4,4],"texture":"#panel"}}},
              {"from":[0,8,0],"to":[3,16,8],"faces":{
                "west":{"uv":[4,4,12,12],"texture":"#panel"},
                "east":{"uv":[12,12,4,4],"texture":"#panel"}}},
              {"from":[0,8,8],"to":[3,16,16],"faces":{
                "west":{"uv":[12,12,4,4],"texture":"#panel"},
                "east":{"uv":[4,4,12,12],"texture":"#panel"}}},
              {"from":[0,0,0],"to":[3,16,4],"faces":{
                "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
                "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "glass_door",
            CULLED,
            SWING,
            "glass_door_bottom_first_right.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "panel":"minecraft:block/glass","particle":"minecraft:block/glass"},
             "elements":[
              {"from":[0,0,0],"to":[3,8,8],"faces":{
                "west":{"uv":[12,12,4,4],"texture":"#panel"},
                "east":{"uv":[4,4,12,12],"texture":"#panel"}}},
              {"from":[0,0,8],"to":[3,8,16],"faces":{
                "west":{"uv":[4,4,12,12],"texture":"#panel"},
                "east":{"uv":[12,12,4,4],"texture":"#panel"}}},
              {"from":[0,8,0],"to":[3,16,8],"faces":{
                "west":{"uv":[4,4,12,12],"texture":"#panel"},
                "east":{"uv":[12,12,4,4],"texture":"#panel"}}},
              {"from":[0,8,8],"to":[3,16,16],"faces":{
                "west":{"uv":[12,12,4,4],"texture":"#panel"},
                "east":{"uv":[4,4,12,12],"texture":"#panel"}}},
              {"from":[0,0,12],"to":[3,16,16],"faces":{
                "south":{"uv":[3,10.6667,0,16],"texture":"#t0"},
                "west":{"uv":[4,10.6667,0,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "shoji_door",
            HEADED,
            PANEL,
            "shoji_door_top_first.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "particle":"minecraft:block/cherry_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,14,2],"faces":{
                "north":{"uv":[0,0,3,4.8696],"texture":"#t0"}}},
              {"from":[4,2,0],"to":[8,10,2],"faces":{
                "north":{"uv":[0,0,4,8],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "shoji_door",
            HEADED,
            PANEL,
            "shoji_door_bottom_first.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "particle":"minecraft:block/cherry_planks"},
             "elements":[{"from":[0,0,0],"to":[3,16,2],"faces":{
              "north":{"uv":[0,10.4348,3,16],"texture":"#t0"},
              "down":{"uv":[0,0,3,2],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "shoji_door",
            SLIDING,
            PANEL,
            "shoji_door_top_first.json",
            """
            {"ambientocclusion":false,"textures":{"t0":"block/oak",
              "particle":"minecraft:block/cherry_planks"},
             "elements":[
              {"from":[0,0,0],"to":[3,14,2],"faces":{
                "north":{"uv":[0,0,3,4.8696],"texture":"#t0"}}},
              {"from":[4,2,0],"to":[8,10,2],"faces":{
                "north":{"uv":[0,0,4,8],"texture":"#t0"},
                "down":{"uv":[0,0,4,2],"texture":"#t0"}}},
              {"from":[9,4,0],"to":[12,6,2],"faces":{
                "down":{"uv":[0,0,3,2],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "shoji_door",
            SLIDING,
            PANEL,
            "shoji_door_middle_inner.json",
            """
            {"ambientocclusion":false,"textures":{
              "particle":"minecraft:block/cherry_planks"},"elements":[]}"""));
  }

  @ParameterizedTest(name = "{3}")
  @MethodSource("models")
  void writesEachCellModelAsThePythonSlicerDid(
      final String style,
      final Options options,
      final String project,
      final String file,
      final String expected)
      throws IOException {
    DoorSlicer.slice(style, project(project), assets, options);
    assertEquals(compact(expected), read(file));
  }

  static Stream<Arguments> sets() {
    return Stream.of(
        Arguments.of(DOOR, SWING, 48, List.of("_left", "_left_open", "_right", "_right_open")),
        Arguments.of(CULLED, SWING, 48, List.of("_left", "_left_open", "_right", "_right_open")),
        Arguments.of(SLIDING, PANEL, 12, List.of("")),
        Arguments.of(HEADED, PANEL, 12, List.of("")));
  }

  @ParameterizedTest
  @MethodSource("sets")
  void writesOneSetOfModelsForEveryCellAndCountsThem(
      final Options options, final String project, final int count, final List<String> suffixes)
      throws IOException {
    assertEquals(count, DoorSlicer.slice("glass_door", project(project), assets, options));
    assertEquals(names("glass_door", suffixes), written());
  }

  @Test
  void leavesTheProjectUntouched() {
    final Project project = project(SWING);
    DoorSlicer.slice("glass_door", project, assets, CULLED);
    assertEquals(JsonReader.parse(SWING), project.data());
  }

  @Test
  void failsWhenTheAssetsFolderCannotBeWritten() throws IOException {
    final Path blocker = assets.resolve("models");
    Files.writeString(blocker, "");
    assertThrows(
        UncheckedIOException.class,
        () -> DoorSlicer.slice("glass_door", project(SWING), assets, DOOR));
  }
}
