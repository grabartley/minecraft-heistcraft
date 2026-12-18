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
  @DisplayName("the hatch codec keeps the block set type it was built with")
  void codecKeepsTheBlockSetType() {
    final HatchBlock hatch = new HatchBlock(BlockSetType.COPPER, AbstractBlock.Settings.create());

    final HatchBlock decoded =
        HatchBlock.CODEC
            .codec()
            .parse(
                JsonOps.INSTANCE,
                HatchBlock.CODEC.codec().encodeStart(JsonOps.INSTANCE, hatch).getOrThrow())
            .getOrThrow();

    assertSame(BlockSetType.COPPER, decoded.blockSetType());
  }
}
