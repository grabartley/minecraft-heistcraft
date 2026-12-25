package com.grahambartley.heistcraft.block;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.structure.DoorHinges;
import com.grahambartley.heistcraft.structure.SlidingPanel;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SlidingDoorBlockTest {

  private static final SlidingDoorBlock DOOR =
      new SlidingDoorBlock(
          BlockSetType.CHERRY,
          DoorSettings.cherry(MapColor.TERRACOTTA_WHITE, DoorSettings.LIGHT_WOOD_STRENGTH).get());

  private static Stream<Arguments> controllers() {
    return Stream.of(
        Arguments.of(DoorSegment.BOTTOM, DoorColumn.ONLY, true),
        Arguments.of(DoorSegment.BOTTOM, DoorColumn.FIRST, true),
        Arguments.of(DoorSegment.BOTTOM, DoorColumn.INNER, false),
        Arguments.of(DoorSegment.BOTTOM, DoorColumn.LAST, false),
        Arguments.of(DoorSegment.MIDDLE, DoorColumn.FIRST, false),
        Arguments.of(DoorSegment.TOP, DoorColumn.ONLY, false));
  }

  private static BlockState cell(final int cover) {
    return DOOR.getDefaultState()
        .with(DoorBlock.FACING, Direction.NORTH)
        .with(DoorBlock.HINGE, DoorHinges.hingedAtFirstColumn(Direction.NORTH))
        .with(SlidingDoorBlock.COVER, cover);
  }

  @Test
  @DisplayName("a freshly placed cell is fully covered, so a new sliding door stands shut")
  void aFreshCellIsShut() {
    assertEquals(SlidingPanel.FULL_COVER, DOOR.getDefaultState().get(SlidingDoorBlock.COVER));
  }

  @ParameterizedTest(name = "{0} {1}")
  @MethodSource("controllers")
  @DisplayName("only the bottom cell of the first column carries the block entity")
  void onlyTheOriginIsTheController(
      final DoorSegment segment, final DoorColumn column, final boolean controller) {
    assertEquals(
        controller,
        SlidingDoorBlock.isController(
            DOOR.getDefaultState()
                .with(BaseDoorBlock.SEGMENT, segment)
                .with(BaseDoorBlock.COLUMN, column)));
  }

  @Test
  @DisplayName(
      "the chunk draws nothing for a sliding door, because its block entity draws the panel")
  void theChunkDrawsNothing() {
    assertEquals(BlockRenderType.INVISIBLE, cell(4).getRenderType());
  }

  @Test
  @DisplayName("the shape of a cell is its cover, so collision follows the panel")
  void theShapeFollowsTheCover() {
    assertTrue(cell(0).getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
    assertEquals(
        0.25,
        cell(1)
            .getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getMax(Direction.Axis.X),
        1.0e-9);
    assertEquals(
        1.0,
        cell(4).getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getMax(Direction.Axis.X),
        1.0e-9);
  }

  @Test
  @DisplayName("a sliding door can be placed while sliding doors are on")
  void placeableWhileEnabled() {
    assertEquals(Optional.empty(), DOOR.refusalUnder(HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("a sliding door refuses to be placed while sliding doors are off")
  void refusedWhileDisabled() {
    assertEquals(
        Optional.of(RefusalReason.SLIDING_DOORS_DISABLED),
        DOOR.refusalUnder(with(SlidingDoorConfig.SLIDING_DOORS_ENABLED, false)));
  }

  @Test
  @DisplayName("a swinging door is not held back by the sliding switch")
  void swingingDoorsIgnoreTheSlidingSwitch() {
    final BaseDoorBlock swinging =
        new AnimatedLeafDoorBlock(
            BlockSetType.OAK,
            DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH).get());

    assertFalse(
        swinging.refusalUnder(with(SlidingDoorConfig.SLIDING_DOORS_ENABLED, false)).isPresent());
  }

  @Test
  @DisplayName("a sliding door sounds its own slide and ends on its set's door sounds")
  void aSlidingDoorSoundsItsOwnSlide() {
    assertEquals(DoorSoundEvents.SHOJI_SLIDE, DOOR.panelSounds().orElseThrow().travel());
    assertEquals(DOOR.getBlockSetType().doorClose(), DOOR.panelSounds().orElseThrow().shut());
    assertTrue(DOOR.soundsItsOwnMovement());
  }
}
