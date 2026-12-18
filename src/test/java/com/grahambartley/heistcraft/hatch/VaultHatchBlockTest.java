package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultHatchBlockTest {

  @Test
  @DisplayName("the vault hatch codec keeps the block set type it was built with")
  void codecKeepsTheBlockSetType() {
    final VaultHatchBlock hatch =
        new VaultHatchBlock(BlockSetType.IRON, AbstractBlock.Settings.create());

    final VaultHatchBlock decoded =
        VaultHatchBlock.CODEC
            .codec()
            .parse(
                JsonOps.INSTANCE,
                VaultHatchBlock.CODEC.codec().encodeStart(JsonOps.INSTANCE, hatch).getOrThrow())
            .getOrThrow();

    assertSame(BlockSetType.IRON, decoded.blockSetType());
  }
}
