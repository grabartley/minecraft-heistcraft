package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SwingSetTest {

  private static final String BASE = "test_door_bottom_first";
  private static final String PARTICLE = "heistcraft:block/test_door_bottom_first";
  private static final String STILE =
      """
      {"from":[0,0,0],"to":[3,16,4],"faces":{
        "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
        "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}""";

  @TempDir Path out;

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(final String text) {
    return (Map<String, Object>) JsonReader.parse(text);
  }

  private static String compact(final String text) {
    return text.replaceAll("\\s", "") + "\n";
  }

  private int write() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    return SwingSet.write(out, BASE, List.of(map(STILE)), slots, PARTICLE);
  }

  static Stream<Arguments> files() {
    return Stream.of(
        Arguments.of(
            "_left.json",
            """
            {"ambientocclusion":false,
             "textures":{"t0":"block/oak","particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[{"from":[0,0,0],"to":[3,16,4],"faces":{
               "north":{"uv":[0,10.6667,3,16],"texture":"#t0"},
               "west":{"uv":[0,10.6667,4,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "_right.json",
            """
            {"ambientocclusion":false,
             "textures":{"t0":"block/oak","particle":"heistcraft:block/test_door_bottom_first"},
             "elements":[{"from":[0,0,12],"to":[3,16,16],"faces":{
               "south":{"uv":[3,10.6667,0,16],"texture":"#t0"},
               "west":{"uv":[4,10.6667,0,16],"texture":"#t0"}}}]}"""),
        Arguments.of(
            "_left_open.json", "{\"parent\":\"heistcraft:block/test_door_bottom_first_right\"}"),
        Arguments.of(
            "_right_open.json", "{\"parent\":\"heistcraft:block/test_door_bottom_first_left\"}"));
  }

  @ParameterizedTest
  @MethodSource("files")
  void writesEachHingeAndItsOpenStateAsThePythonSlicerDid(
      final String suffix, final String expected) throws IOException {
    write();
    assertEquals(compact(expected), Files.readString(out.resolve(BASE + suffix)));
  }

  @Test
  void countsTheFourModelsItWrites() throws IOException {
    assertEquals(4, write());
    try (Stream<Path> files = Files.list(out)) {
      assertEquals(4, files.count());
    }
  }

  @Test
  void leavesTheGivenElementsUntouched() {
    final Map<String, Object> stile = map(STILE);
    SwingSet.write(out, BASE, List.of(stile), new Slots(), PARTICLE);
    assertEquals(map(STILE), stile);
  }

  @Test
  void failsWhenTheModelFolderCannotBeWritten() throws IOException {
    final Path blocker = out.resolve("block");
    Files.writeString(blocker, "");
    assertThrows(
        UncheckedIOException.class,
        () -> SwingSet.write(blocker.resolve("x"), BASE, List.of(), new Slots(), PARTICLE));
  }
}
