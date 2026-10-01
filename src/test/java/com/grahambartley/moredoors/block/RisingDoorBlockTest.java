package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.PanelSounds;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RisingDoorBlockTest {

  private static final BlockPos ORIGIN = new BlockPos(3, 64, -7);

  private static final RisingDoorBlock DOOR =
      new RisingDoorBlock(
          BlockSetType.IRON,
          DoorSettings.metal(MapColor.IRON_GRAY).get(),
          DoorInteractionPipeline.STANDARD) {
        @Override
        public boolean hasFixedHead() {
          return false;
        }

        @Override
        public PanelSounds panelSounds() {
          return new PanelSounds(
              SoundEvents.BLOCK_CHAIN_STEP,
              1,
              SoundEvents.BLOCK_IRON_DOOR_CLOSE,
              SoundEvents.BLOCK_IRON_DOOR_OPEN);
        }
      };

  @Test
  @DisplayName("every cell of a rising door is felt from the top, where the panel goes")
  void everyCellHeadsUp() {
    for (final Direction facing :
        new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
      assertEquals(
          Direction.UP, DOOR.pocketOf(DOOR.getDefaultState().with(BaseDoorBlock.FACING, facing)));
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("a rising door fills the whole doorway as one panel, even where a swing would split")
  void aRisingDoorFillsTheDoorwayUnsplit(final int width) {
    final Opening opening = new Opening(ORIGIN, Direction.NORTH, width, 3);

    assertEquals(
        new DoorStructure(ORIGIN, Direction.NORTH, width, 3, width, DoorMotion.RISE),
        DOOR.planStructure(null, opening, true, ORIGIN.up()));
  }

  private static BlockState cell(final boolean open, final DoorSegment segment, final int cover) {
    return DOOR.getDefaultState()
        .with(BaseDoorBlock.FACING, Direction.NORTH)
        .with(BaseDoorBlock.OPEN, open)
        .with(BaseDoorBlock.SEGMENT, segment)
        .with(SlidingDoorBlock.COVER, cover);
  }

  private static Stream<Arguments> bands() {
    return Stream.of(
        Arguments.of(true, DoorSegment.TOP, 1, true),
        Arguments.of(true, DoorSegment.TOP, 2, false),
        Arguments.of(false, DoorSegment.TOP, 1, false),
        Arguments.of(true, DoorSegment.MIDDLE, 1, false),
        Arguments.of(true, DoorSegment.BOTTOM, 1, false));
  }

  @ParameterizedTest(name = "open {0}, {1}, cover {2}")
  @MethodSource("bands")
  @DisplayName("only the band of an open door's top row is stowed")
  void onlyTheTopBandOfAnOpenDoorIsStowed(
      final boolean open, final DoorSegment segment, final int cover, final boolean stowed) {
    assertEquals(stowed, RisingDoorBlock.isStowedBand(cell(open, segment, cover)));
  }

  @Test
  @DisplayName("the stowed band can be aimed at but not walked into")
  void theStowedBandIsSeenButNotFelt() {
    final BlockState band = cell(true, DoorSegment.TOP, 1);

    assertFalse(band.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
    assertTrue(band.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
  }

  @Test
  @DisplayName("a band coming down on a closing door is felt, so it can never close on anyone")
  void aClosingBandIsFelt() {
    assertFalse(
        cell(false, DoorSegment.TOP, 1)
            .getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .isEmpty());
  }
}
