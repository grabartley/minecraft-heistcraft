package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TemplateFilesTest {

  private static NbtList ints(final int... values) {
    final NbtList list = new NbtList();
    for (final int value : values) {
      list.add(NbtInt.of(value));
    }
    return list;
  }

  private static NbtCompound template() {
    final NbtCompound root = new NbtCompound();
    root.put("size", ints(3, 4, 5));
    final NbtCompound properties = new NbtCompound();
    properties.putString("orientation", "down_north");
    final NbtCompound entry = new NbtCompound();
    entry.putString("Name", "minecraft:jigsaw");
    entry.put("Properties", properties);
    final NbtList palette = new NbtList();
    palette.add(entry);
    root.put("palette", palette);
    final NbtCompound data = new NbtCompound();
    data.putString("name", "heistcraft:a");
    data.putString("target", "heistcraft:b");
    data.putString("pool", "heistcraft:rooms");
    data.putString("final_state", "minecraft:stone");
    data.putString("joint", "aligned");
    final NbtCompound block = new NbtCompound();
    block.put("pos", ints(1, 2, 3));
    block.putInt("state", 0);
    block.put("nbt", data);
    final NbtList blocks = new NbtList();
    blocks.add(block);
    root.put("blocks", blocks);
    return root;
  }

  private static NbtCompound exemption(final String reason) {
    final NbtCompound tag = new NbtCompound();
    tag.put("pos", ints(1, 1, 1));
    tag.put("rule", NbtString.of("OVERHANG"));
    tag.put("reason", NbtString.of(reason));
    return tag;
  }

  @Test
  @DisplayName("a template keeps its size, blocks and jigsaws")
  void parsesATemplate() {
    final Template template = TemplateFiles.parse("vault/a", template());
    assertEquals(4, template.sizeY());
    final Template.Block block = template.jigsaws().getFirst();
    assertEquals(List.of(1, 2, 3), List.of(block.x(), block.y(), block.z()));
    assertEquals("down", block.jigsaw().facing());
    assertEquals("north", block.jigsaw().top());
    assertEquals("minecraft:stone", block.jigsaw().finalState());
  }

  @Test
  @DisplayName("an exemption is read with its reason")
  void readsExemptions() {
    final NbtCompound root = template();
    final NbtList tags = new NbtList();
    tags.add(exemption("a sign bracket"));
    root.put(TemplateFiles.EXEMPTIONS, tags);
    final Template.Exemption tag = TemplateFiles.parse("vault/a", root).exemptions().getFirst();
    assertEquals(AuditRule.OVERHANG, tag.rule());
    assertEquals("a sign bracket", tag.reason());
  }

  @Test
  @DisplayName("an exemption with no reason is refused")
  void refusesASilentExemption() {
    final NbtCompound root = template();
    final NbtList tags = new NbtList();
    tags.add(exemption(" "));
    root.put(TemplateFiles.EXEMPTIONS, tags);
    assertThrows(IllegalArgumentException.class, () -> TemplateFiles.parse("vault/a", root));
  }
}
