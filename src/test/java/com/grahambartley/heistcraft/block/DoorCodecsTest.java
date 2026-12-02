package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorCodecsTest {

  @Test
  @DisplayName("a door codec writes the block set type and settings under the vanilla names")
  void writesVanillaFieldNames() {
    final BookshelfDoorBlock door =
        new BookshelfDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());

    final var written =
        BookshelfDoorBlock.CODEC.codec().encodeStart(JsonOps.INSTANCE, door).getOrThrow();

    assertEquals("oak", written.getAsJsonObject().get("block_set_type").getAsString());
    assertTrue(written.getAsJsonObject().has("properties"));
  }

  @Test
  @DisplayName("a door codec reads the block set type back")
  void readsTheBlockSetTypeBack() {
    final BookshelfDoorBlock door =
        new BookshelfDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());
    final var written =
        BookshelfDoorBlock.CODEC.codec().encodeStart(JsonOps.INSTANCE, door).getOrThrow();

    assertEquals(
        BlockSetType.OAK,
        BookshelfDoorBlock.CODEC
            .codec()
            .parse(JsonOps.INSTANCE, written)
            .getOrThrow()
            .getBlockSetType());
  }
}
