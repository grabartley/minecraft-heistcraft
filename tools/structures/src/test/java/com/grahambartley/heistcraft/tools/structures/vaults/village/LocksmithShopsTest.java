package com.grahambartley.heistcraft.tools.structures.vaults.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtFiles;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtReader;
import com.grahambartley.heistcraft.tools.structures.template.TemplateSaver;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LocksmithShopsTest {

  @TempDir Path shipped;
  @TempDir Path out;

  @ParameterizedTest
  @ValueSource(strings = {"plains", "savanna", "snowy", "taiga"})
  void exemptsTheShopDoorFromReach(final String biome) {
    final NbtList exemptions =
        (NbtList) LocksmithShops.patch(biome, shop()).get(TemplateSaver.EXEMPTIONS);
    assertEquals(
        List.of(
            Nbt.compound(
                "pos", NbtList.ints(1, 1, 4), "rule", "REACH", "reason", LocksmithShops.EAVE)),
        exemptions.items());
  }

  @Test
  void leavesTheDesertShopUnexempted() {
    assertFalse(LocksmithShops.patch("desert", shop()).containsKey(TemplateSaver.EXEMPTIONS));
  }

  @Test
  void pavesThePlainsEntranceWithCobblestone() {
    assertEquals(
        "minecraft:cobblestone",
        entrance(LocksmithShops.patch("plains", shop())).get("final_state"));
    assertEquals(
        "minecraft:air", entrance(LocksmithShops.patch("taiga", shop())).get("final_state"));
  }

  @Test
  void writesEveryBiomesShopFromWhatShips() {
    final OutputTree seed = new OutputTree(shipped);
    LocksmithShops.BIOMES.forEach(b -> seed.nbt(path(b), shop()));
    final OutputTree tree = new OutputTree(out);
    LocksmithShops.write(tree, shipped);
    assertEquals(5, tree.written().size());
    final Map<String, Object> plains =
        NbtReader.read(NbtFiles.payload(out.resolve(path("plains"))));
    assertEquals("minecraft:cobblestone", entrance(plains).get("final_state"));
  }

  private static String path(final String biome) {
    return "structure/village/" + biome + "/locksmith_shop.nbt";
  }

  private static Map<String, Object> shop() {
    final Map<String, Object> jigsaw =
        Nbt.compound(
            "id", "minecraft:jigsaw",
            "name", "minecraft:building_entrance",
            "final_state", "minecraft:air");
    final List<Map<String, Object>> blocks = new ArrayList<>();
    blocks.add(Nbt.compound("pos", NbtList.ints(0, 0, 0), "state", 0));
    blocks.add(Nbt.compound("pos", NbtList.ints(0, 1, 0), "state", 0, "nbt", jigsaw));
    return Nbt.compound("blocks", NbtList.compounds(blocks));
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> entrance(final Map<String, Object> root) {
    return (Map<String, Object>)
        ((Map<String, Object>) ((NbtList) root.get("blocks")).items().get(1)).get("nbt");
  }
}
