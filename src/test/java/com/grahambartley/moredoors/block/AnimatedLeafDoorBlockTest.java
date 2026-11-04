package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.structure.DoorStructure;
import java.util.Optional;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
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
          DoorInteractionPipeline.STANDARD) {
        @Override
        public boolean isController(final BlockState state) {
          return false;
        }

        @Override
        public Optional<RefusalReason> refusalToHeadFor(
            final ServerWorld world, final DoorStructure structure, final boolean open) {
          return Optional.empty();
        }

        @Override
        public boolean isHeldByItsLock(final boolean open) {
          return true;
        }

        @Override
        public Optional<SoundCue> landing(final boolean open) {
          return Optional.empty();
        }

        @Override
        public SoundCue travel() {
          return SoundCue.block(SoundEvents.BLOCK_CHAIN_STEP, 1.0f, 1.0f);
        }

        @Override
        public int travelEveryTicks() {
          return 1;
        }

        @Override
        public int swingTicksIn(final ServerWorld world, final DoorStructure structure) {
          return 1;
        }
      };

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
    assertEquals(null, door.createBlockEntity(BlockPos.ORIGIN, door.getDefaultState()));
  }
}
