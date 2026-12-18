package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.StructureBlock;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class HatchBlockTest {

  @Test
  @DisplayName("as a structure block, a hatch reports the block set type it was built with")
  void reportsItsBlockSetTypeAsAStructureBlock() {
    final StructureBlock hatch = new HatchBlock(BlockSetType.IRON, AbstractBlock.Settings.create());

    assertSame(BlockSetType.IRON, hatch.blockSetType());
  }

  @Test
  @DisplayName("the hatch codec writes the block set type it was built with")
  void codecWritesTheBlockSetType() {
    final HatchBlock hatch = new HatchBlock(BlockSetType.COPPER, AbstractBlock.Settings.create());

    final String written =
        HatchBlock.CODEC
            .codec()
            .encodeStart(JsonOps.INSTANCE, hatch)
            .getOrThrow()
            .getAsJsonObject()
            .get("block_set_type")
            .getAsString();

    assertSame(
        BlockSetType.COPPER,
        BlockSetType.stream()
            .filter(type -> type.name().equals(written))
            .findFirst()
            .orElseThrow());
  }
}
