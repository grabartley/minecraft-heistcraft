package com.grahambartley.heistcraft.client.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.function.Supplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CamouflageBakedModelTest {

  @Test
  @DisplayName("it draws through the Fabric renderer so a cell can read its own look")
  void itIsNotAVanillaAdapter() {
    assertFalse(
        new CamouflageBakedModel(mock(BakedModel.class), new ClientCamouflage())
            .isVanillaAdapter());
  }

  @Test
  @DisplayName("the copied model rolls as the copied block would at the shut position")
  void seedsAsTheCopiedBlockAtItsPosition() {
    final BlockState look = new Block(AbstractBlock.Settings.create()).getDefaultState();
    final BlockPos closed = new BlockPos(5, 6, 7);
    final Random door = Random.create(999L);

    final Supplier<Random> seeded = CamouflageBakedModel.seededAs(() -> door, look, closed);

    final long expected = Random.create(MathHelper.hashCode(closed)).nextLong();
    assertEquals(expected, seeded.get().nextLong());
    assertEquals(expected, seeded.get().nextLong(), "each face list starts from the same seed");
  }
}
