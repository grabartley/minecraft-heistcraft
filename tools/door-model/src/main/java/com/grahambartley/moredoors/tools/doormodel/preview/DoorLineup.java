package com.grahambartley.moredoors.tools.doormodel.preview;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import com.grahambartley.moredoors.tools.doormodel.num.Py;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class DoorLineup {

  public static final String DEFAULT_SIZE = "1x2";
  public static final int DEFAULT_PER_ROW = 12;

  public record Options(Path assets, Size size, int perRow, Path out, Path vanilla) {

    public static Options defaults(final Path assets) {
      return new Options(
          assets,
          Size.parse(DEFAULT_SIZE),
          DEFAULT_PER_ROW,
          ArtFolder.preview("lineup"),
          ArtFolder.vanilla());
    }
  }

  private DoorLineup() {}

  public static String render(final Options options) {
    final int width = options.size().width();
    final int height = options.size().height();
    final Stage stage = new Stage(options.assets(), options.vanilla());
    final List<String> styles = styles(options.assets());
    for (int index = 0; index < styles.size(); index++) {
      final long stageX = (long) (index % options.perRow()) * (width + 1) * 16;
      final int before = stage.elements().size();
      DoorStager.stageDoor(stage, styles.get(index), width, height, stageX, false, true);
      final long rise = (long) (index / options.perRow()) * (height + 1) * 16;
      for (final Map<String, Object> cube :
          stage.elements().subList(before, stage.elements().size())) {
        for (final String key : List.of("from", "to", "origin")) {
          final List<Object> point = Docs.list(cube.get(key));
          point.set(1, Py.sub(point.get(1), rise));
        }
      }
    }
    return stage.save(options.out());
  }

  private static List<String> styles(final Path assets) {
    try (Stream<Path> files = Files.list(assets.resolve("blockstates"))) {
      return files
          .map(file -> file.getFileName().toString())
          .filter(name -> name.endsWith("_door.json") && !name.startsWith("."))
          .map(name -> name.substring(0, name.length() - ".json".length()))
          .sorted()
          .toList();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
