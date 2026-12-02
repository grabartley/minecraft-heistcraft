package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorbellGetawayTest {

  private static final DoorbellGetaway GETAWAY =
      new DoorbellGetaway(World.OVERWORLD, BlockPos.ORIGIN, 1000L);

  @ParameterizedTest
  @CsvSource({"1000,false", "1100,false", "1101,true"})
  @DisplayName("the getaway runs for five seconds from the ring")
  void endsAfterFiveSeconds(final long now, final boolean over) {
    assertEquals(over, GETAWAY.isOverAt(now));
  }

  @ParameterizedTest
  @CsvSource({"15.0,false", "16.5,true", "40.0,true"})
  @DisplayName("sixteen blocks from the bell is far enough")
  void needsSixteenBlocks(final double away, final boolean escaped) {
    assertEquals(escaped, GETAWAY.isEscapedBy(World.OVERWORLD, new Vec3d(0.5 + away, 0.5, 0.5)));
  }

  @Test
  @DisplayName("a portal is not a getaway")
  void anotherDimensionDoesNotCount() {
    assertFalse(GETAWAY.isEscapedBy(World.NETHER, new Vec3d(100.0, 0.0, 0.0)));
  }
}
