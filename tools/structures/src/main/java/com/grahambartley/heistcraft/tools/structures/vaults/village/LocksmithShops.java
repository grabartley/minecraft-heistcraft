package com.grahambartley.heistcraft.tools.structures.vaults.village;

import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtFiles;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtList;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtReader;
import com.grahambartley.heistcraft.tools.structures.template.TemplateSaver;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class LocksmithShops {

  public static final List<String> BIOMES =
      List.of("desert", "plains", "savanna", "snowy", "taiga");
  static final int[] DOOR = {1, 1, 4};
  static final String EAVE =
      "the roof eave counts as a way in but is out of reach from the ground, and the door is"
          + " reached from the street";

  private LocksmithShops() {}

  public static void write(final OutputTree out, final Path shippedRoot) {
    for (final String biome : BIOMES) {
      final String relative = "structure/village/" + biome + "/locksmith_shop.nbt";
      out.nbt(
          relative, patch(biome, NbtReader.read(NbtFiles.payload(shippedRoot.resolve(relative)))));
    }
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> patch(final String biome, final Map<String, Object> root) {
    if (!biome.equals("desert")) {
      root.put(
          TemplateSaver.EXEMPTIONS,
          NbtList.compounds(
              List.of(Nbt.compound("pos", NbtList.ints(DOOR), "rule", "REACH", "reason", EAVE))));
    }
    if (biome.equals("plains")) {
      for (final Object item : ((NbtList) root.get("blocks")).items()) {
        final Map<String, Object> tag =
            (Map<String, Object>) ((Map<String, Object>) item).get("nbt");
        if (tag != null
            && "minecraft:jigsaw".equals(tag.get("id"))
            && "minecraft:building_entrance".equals(tag.get("name"))) {
          tag.put("final_state", "minecraft:cobblestone");
        }
      }
    }
    return root;
  }
}
