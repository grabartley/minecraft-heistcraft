package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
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

  public record Entry(String style, ModelSwap swap) {}

  public record Options(
      Path assets,
      Size size,
      int perRow,
      List<Entry> entries,
      String wall,
      Path out,
      Path vanilla) {

    public static Options defaults(final Path assets) {
      return new Options(
          assets,
          Size.parse(DEFAULT_SIZE),
          DEFAULT_PER_ROW,
          List.of(),
          null,
          ArtFolder.preview("lineup"),
          ArtFolder.vanilla());
    }
  }

  private DoorLineup() {}

  public static String render(final Options options) {
    final int width = options.size().width();
    final int height = options.size().height();
    final Stage stage = new Stage(options.assets(), options.vanilla());
    final List<Entry> entries =
        options.entries().isEmpty()
            ? styles(options.assets()).stream().map(s -> new Entry(s, ModelSwap.NONE)).toList()
            : options.entries();
    final int gap = options.wall() != null ? 2 : 1;
    for (int index = 0; index < entries.size(); index++) {
      final Entry entry = entries.get(index);
      final long stageX = (long) (index % options.perRow()) * (width + gap) * 16;
      final int before = stage.elements().size();
      stage.useSwap(entry.swap());
      DoorStager.stageDoor(
          stage, entry.style(), width, height, stageX, Opening.CLOSED, true, CellState.NONE);
      stage.useSwap(ModelSwap.NONE);
      if (options.wall() != null) {
        DoorStager.stageWall(stage, options.wall(), width, height, stageX);
      }
      final long rise = (long) (index / options.perRow()) * (height + gap) * 16;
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
