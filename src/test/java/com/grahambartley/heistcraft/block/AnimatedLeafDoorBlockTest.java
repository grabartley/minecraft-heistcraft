package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.registry.DoorSettings;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AnimatedLeafDoorBlockTest {

  private final AnimatedLeafDoorBlock door =
      new AnimatedLeafDoorBlock(
          BlockSetType.IRON,
          DoorSettings.metal(MapColor.IRON_GRAY).get(),
          DoorInteractionPipeline.STANDARD);

  @Test
  @DisplayName("an animated leaf starts at rest and the chunk draws none of it")
  void anAnimatedLeafStartsAtRestUndrawn() {
    assertFalse(door.getDefaultState().get(AnimatedLeafDoor.MOVING));
    assertEquals(BlockRenderType.INVISIBLE, door.getDefaultState().getRenderType());
  }

  @Test
  @DisplayName("an animated leaf tells the player why it refused, so nothing else needs to")
  void anAnimatedLeafReportsItsOwnRefusals() {
    assertTrue(door.reportsItsOwnRefusals());
  }

  @Test
  @DisplayName("a cell that is not the controller carries no block entity")
  void onlyTheControllerCarriesTheEntity() {
    assertEquals(
        null,
        door.createBlockEntity(
            BlockPos.ORIGIN, door.getDefaultState().with(BaseDoorBlock.SEGMENT, DoorSegment.TOP)));
  }

  @Test
  @DisplayName("the block serialises as itself rather than as a vanilla door")
  void usesItsOwnCodec() {
    assertSame(AnimatedLeafDoorBlock.CODEC, door.getCodec());
  }
}
