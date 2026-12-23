package com.grahambartley.heistcraft.tools.structures.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtFiles;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TemplateSaverTest {

  @TempDir Path root;

  @Test
  void sharesOnePaletteEntryPerStateInSaveOrder() {
    final Template t = new Template("p", 2, 2, 1);
    t.set(0, 1, 0, "stone");
    t.set(1, 0, 0, "dirt");
    t.set(0, 0, 0, "stone");
    final Map<String, Object> tag = TemplateSaver.rootTag(t);
    final NbtList palette = (NbtList) tag.get("palette");
    assertEquals(2, palette.items().size());
    assertEquals(Map.of("Name", "minecraft:stone"), palette.items().get(0));
    final NbtList blocks = (NbtList) tag.get("blocks");
    assertEquals(NbtList.ints(0, 0, 0), ((Map<?, ?>) blocks.items().get(0)).get("pos"));
    assertEquals(NbtList.ints(0, 1, 0), ((Map<?, ?>) blocks.items().get(2)).get("pos"));
  }

  @Test
  void writesPropertiesAndTheDataVersion() {
    final Template t = new Template("p", 1, 1, 1);
    t.set(0, 0, 0, BlockState.of("chain", "axis", "y"));
    final Map<String, Object> tag = TemplateSaver.rootTag(t);
    assertEquals(TemplateSaver.DATA_VERSION, tag.get("DataVersion"));
    assertEquals(
        Map.of("Name", "minecraft:chain", "Properties", Map.of("axis", "y")),
        ((NbtList) tag.get("palette")).items().get(0));
  }

  @Test
  void writesExemptionsOnlyWhenThereAreAny() {
    final Template t = new Template("p", 1, 1, 1);
    t.set(0, 0, 0, "stone");
    assertFalse(TemplateSaver.rootTag(t).containsKey(TemplateSaver.EXEMPTIONS));
    t.exempt(0, 0, 0, "ROOM", "why");
    final NbtList exemptions = (NbtList) TemplateSaver.rootTag(t).get(TemplateSaver.EXEMPTIONS);
    assertEquals(
        List.of(Map.of("pos", NbtList.ints(0, 0, 0), "rule", "ROOM", "reason", "why")),
        exemptions.items());
  }

  @Test
  void refusesAFixtureThatWasBuiltOver() {
    final Template t = new Template("p", 1, 1, 1);
    VaultFixtures.marker(t, 0, 0, 0, "entrance");
    t.set(0, 0, 0, "stone");
    assertThrows(IllegalStateException.class, () -> TemplateSaver.checkFixtures(t));
  }

  @Test
  void refusesACrewBoxThatWasBuiltOver() {
    final Template t = new Template("p", 1, 1, 1);
    t.set(0, 0, 0, "heistcraft:deposit_box[facing=north,kind=crew,lock=twin]");
    t.addFixture(Fixture.at("crew_box", new Pos(0, 0, 0)));
    TemplateSaver.checkFixtures(t);
    t.set(0, 0, 0, "stone");
    assertThrows(IllegalStateException.class, () -> TemplateSaver.checkFixtures(t));
  }

  @Test
  void refusesAJigsawThatWasBuiltOver() {
    final Template t = new Template("p", 1, 1, 1);
    t.jigsaw(0, 0, 0, "up", "a", "b");
    t.set(0, 0, 0, "stone");
    assertThrows(IllegalStateException.class, () -> TemplateSaver.checkFixtures(t));
  }

  @Test
  void savesConnectedStatesUnderTheStructureFolder() {
    final Template t = new Template("vault/x/piece", 2, 1, 1);
    t.set(0, 0, 0, "oak_fence");
    t.set(1, 0, 0, "stone");
    TemplateSaver.save(t, new OutputTree(root));
    final Map<String, Object> read =
        NbtReader.read(NbtFiles.payload(root.resolve("structure/vault/x/piece.nbt")));
    final Map<?, ?> fence = (Map<?, ?>) ((NbtList) read.get("palette")).items().get(0);
    assertEquals("true", ((Map<?, ?>) fence.get("Properties")).get("east"));
  }
}
