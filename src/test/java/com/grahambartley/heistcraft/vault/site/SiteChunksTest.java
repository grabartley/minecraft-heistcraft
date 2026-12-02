package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SiteChunksTest {

  @ParameterizedTest
  @CsvSource({"0,15,1", "0,16,2", "-1,0,2", "-16,-1,1", "-17,-16,2", "-17,16,4"})
  @DisplayName("a box covers each chunk its blocks fall in, once")
  void chunksAcrossABox(final int minX, final int maxX, final int expected) {
    final List<Long> chunks = SiteChunks.of(new BlockBox(minX, 0, 0, maxX, 5, 3));
    assertEquals(expected, chunks.size());
    assertEquals(new ChunkPos(minX >> 4, 0).toLong(), chunks.getFirst());
  }
}
