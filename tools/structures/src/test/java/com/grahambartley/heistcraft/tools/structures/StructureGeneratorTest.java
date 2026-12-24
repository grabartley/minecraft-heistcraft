package com.grahambartley.heistcraft.tools.structures;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.files.GeneratedSync;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtFiles;
import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class StructureGeneratorTest {

  private static final Path REPO = Path.of("../..").toAbsolutePath().normalize();
  private static final Path DATA = REPO.resolve("src/main/resources/data/heistcraft");
  private static final Path LANG =
      REPO.resolve("src/main/resources/assets/heistcraft/lang/en_us.json");

  private static final FileTime OLD = FileTime.fromMillis(1_000_000L);

  @TempDir Path scratch;

  private Path copyOfShippedData() throws IOException {
    final Path root = scratch.resolve("data");
    for (final String folder : StructureGenerator.OWNED_FOLDERS) {
      final Path from = DATA.resolve(folder);
      try (Stream<Path> walk = Files.walk(from)) {
        for (final Path file : walk.filter(Files::isRegularFile).toList()) {
          final Path to = root.resolve(DATA.relativize(file).toString());
          Files.createDirectories(to.getParent());
          Files.copy(file, to);
        }
      }
    }
    return root;
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "write a b", "check a b", "generate a b c"})
  void printsUsageForUnknownArguments(final String args) {
    assertEquals(
        List.of(StructureGenerator.USAGE),
        StructureGenerator.run(args.isEmpty() ? new String[0] : args.split(" ")));
  }

  @Test
  void writeLeavesAnUpToDateTreeAloneAndDeletesStrayFiles() throws IOException {
    final Path root = copyOfShippedData();
    final Path kept = root.resolve("structure/vault/bank/cistern_a.nbt");
    Files.setLastModifiedTime(kept, OLD);
    Files.writeString(root.resolve("worldgen/structure/stray.json"), "{}");
    assertEquals(List.of(), StructureGenerator.write(root, LANG, scratch.resolve("out")));
    assertEquals(OLD, Files.getLastModifiedTime(kept));
    assertTrue(Files.notExists(root.resolve("worldgen/structure/stray.json")));
  }

  @Test
  void writeRestoresAChangedFile() throws IOException {
    final Path root = copyOfShippedData();
    final Path changed = root.resolve("structure/vault/bank/cistern_b.nbt");
    Files.copy(
        root.resolve("structure/vault/bank/cistern_a.nbt"),
        changed,
        StandardCopyOption.REPLACE_EXISTING);
    StructureGenerator.write(root, LANG, scratch.resolve("out"));
    assertArrayEquals(
        NbtFiles.payload(DATA.resolve("structure/vault/bank/cistern_b.nbt")),
        NbtFiles.payload(changed));
  }

  @Test
  void writeChangesNothingWhenLoreKeysAreMissing() throws IOException {
    final Path root = copyOfShippedData();
    final Path lang = scratch.resolve("en_us.json");
    Files.writeString(lang, "{}");
    Files.writeString(root.resolve("worldgen/structure/stray.json"), "{}");
    final List<String> problems = StructureGenerator.write(root, lang, scratch.resolve("out"));
    assertTrue(problems.getFirst().startsWith("lore keys missing from en_us.json: "));
    assertTrue(Files.exists(root.resolve("worldgen/structure/stray.json")));
  }

  @Test
  void summaryCountsGeneratedRewrittenAndDeletedFiles() {
    assertEquals(
        "Generated 199 files, rewrote 2 and deleted 1.",
        StructureGenerator.summary(199, new GeneratedSync.Result(2, 1)));
  }

  @Test
  void reportsLoreKeysMissingFromTheLangFile() throws IOException {
    final Path lang = scratch.resolve("en_us.json");
    Files.writeString(lang, "{}");
    final List<String> problems = StructureGenerator.check(DATA, lang, scratch.resolve("out"));
    assertTrue(problems.getLast().startsWith("lore keys missing from en_us.json: "));
    assertTrue(problems.getLast().contains("book.heistcraft.lore.hideout.informant.title"));
  }

  @Test
  void checkStartsFromAnEmptyScratchFolder() throws IOException {
    final Path out = scratch.resolve("out");
    Files.createDirectories(out.resolve("structure"));
    Files.writeString(out.resolve("structure/leftover.nbt"), "");
    StructureGenerator.check(DATA, LANG, out);
    assertTrue(Files.notExists(out.resolve("structure/leftover.nbt")));
  }

  static Stream<Vault> vaults() {
    return StructureGenerator.VAULTS.stream();
  }

  @ParameterizedTest
  @MethodSource("vaults")
  void leavesEveryTopBoxRoomToOpen(final Vault vault) {
    int boxes = 0;
    for (final Template template : vault.build().templates()) {
      for (final Map.Entry<Pos, String> cell : template.cells().entrySet()) {
        if (cell.getValue().contains("deposit_box[") && cell.getValue().contains("kind=top")) {
          assertEquals(BlockState.AIR, template.cells().get(cell.getKey().offset(0, 1, 0)));
          boxes++;
        }
      }
    }
    assertTrue(boxes > 0);
  }
}
