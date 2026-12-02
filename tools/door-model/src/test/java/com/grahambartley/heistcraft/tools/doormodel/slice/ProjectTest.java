package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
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
import org.junit.jupiter.params.provider.ValueSource;

class ProjectTest {

  @SuppressWarnings("unchecked")
  private static Map<String, Object> json(final String text) {
    return (Map<String, Object>) JsonReader.parse(text);
  }

  static Stream<Arguments> textureCases() {
    return Stream.of(
        Arguments.of(
            "{\"textures\":[{\"name\":\"oak.png\"}]}", new Project.Texture("oak", 16.0, 16.0)),
        Arguments.of(
            "{\"resolution\":{\"width\":32,\"height\":64},\"textures\":[{\"name\":\"oak\"}]}",
            new Project.Texture("oak", 32.0, 64.0)),
        Arguments.of(
            "{\"textures\":[{\"name\":\"a.png\",\"width\":48,\"height\":24}]}",
            new Project.Texture("a", 48.0, 24.0)),
        Arguments.of(
            "{\"textures\":[{\"name\":\"a\",\"uv_width\":8,\"uv_height\":4,"
                + "\"width\":48,\"height\":24}]}",
            new Project.Texture("a", 8.0, 4.0)),
        Arguments.of(
            "{\"resolution\":{\"width\":32,\"height\":32},\"textures\":[{\"name\":\"a\","
                + "\"uv_width\":0,\"uv_height\":0,\"width\":0,\"height\":20}]}",
            new Project.Texture("a", 32.0, 20.0)),
        Arguments.of(
            "{\"textures\":[{\"name\":\"block/x.png.png\"}]}",
            new Project.Texture("block/x.png", 16.0, 16.0)));
  }

  @ParameterizedTest
  @MethodSource("textureCases")
  void readsATexturesIdAndUvSize(final String data, final Project.Texture texture) {
    assertEquals(List.of(texture), Project.of(json(data)).textures());
  }

  @ParameterizedTest
  @ValueSource(strings = {"heistcraft:block/door_hardware", "minecraft:block/oak_planks", "oak"})
  void acceptsATextureTheModShips(final String name) {
    final Project project = Project.of(json("{\"textures\":[{\"name\":\"" + name + "\"}]}"));
    assertEquals(name, project.textures().getFirst().id());
  }

  @ParameterizedTest
  @ValueSource(strings = {"more-doors:block/door_hardware", "othermod:block/x.png", ":block/x"})
  void refusesATextureFromAnotherNamespace(final String name) {
    final Map<String, Object> data = json("{\"textures\":[{\"name\":\"" + name + "\"}]}");
    assertThrows(IllegalArgumentException.class, () -> Project.of(data));
  }

  @Test
  void keepsTexturesInProjectOrder() {
    final Project project =
        Project.of(json("{\"textures\":[{\"name\":\"b.png\"},{\"name\":\"a.png\"}]}"));
    assertEquals(List.of("b", "a"), project.textures().stream().map(Project.Texture::id).toList());
  }

  @Test
  void hasNoTexturesWhenTheProjectListsNone() {
    assertEquals(List.of(), Project.of(json("{\"elements\":[]}")).textures());
  }

  @Test
  void givesBackTheProjectElementsAndData() {
    final Map<String, Object> data = json("{\"elements\":[{\"name\":\"rail\"}]}");
    final Project project = Project.of(data);
    assertSame(data, project.data());
    assertEquals(List.of(Map.of("name", "rail")), project.elements());
  }

  @Test
  void loadsAProjectFromAFile(@TempDir final Path dir) throws IOException {
    final Path file = dir.resolve("door.bbmodel");
    Files.writeString(
        file,
        "{\"resolution\":{\"width\":16,\"height\":32},"
            + "\"textures\":[{\"name\":\"door.png\"}],\"elements\":[]}");
    final Project project = Project.load(file);
    assertEquals(List.of(new Project.Texture("door", 16.0, 32.0)), project.textures());
    assertEquals(List.of(), project.elements());
  }
}
