package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.block.BlockState;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorbellBlockTest {

  private static final DoorbellBlock DOORBELL = new DoorbellBlock(Doorbells.settings());

  private static Stream<Arguments> placements() {
    return Stream.of(BlockFace.values())
        .flatMap(
            face ->
                Direction.Type.HORIZONTAL.stream()
                    .flatMap(
                        facing ->
                            Stream.of(true, false)
                                .map(pressed -> Arguments.of(face, facing, pressed))));
  }

  @Test
  @DisplayName("a doorbell hangs on a wall unpressed until someone places or presses it")
  void defaultsToAnUnpressedWallBell() {
    final BlockState state = DOORBELL.getDefaultState();

    assertEquals(BlockFace.WALL, state.get(ButtonBlock.FACE));
    assertFalse(state.get(ButtonBlock.POWERED));
  }

  @Test
  @DisplayName("a doorbell is built from copper, and sounds like it when placed or broken")
  void soundsLikeCopper() {
    assertEquals(BlockSoundGroup.COPPER, DOORBELL.getDefaultState().getSoundGroup());
  }

  @ParameterizedTest
  @EnumSource(Direction.class)
  @DisplayName("a pressed doorbell gives no redstone signal on any side, so it never opens a door")
  void aPressedDoorbellGivesNoSignal(final Direction side) {
    final BlockState pressed = DOORBELL.getDefaultState().with(ButtonBlock.POWERED, true);

    assertFalse(pressed.emitsRedstonePower());
    assertEquals(0, pressed.getWeakRedstonePower(null, BlockPos.ORIGIN, side));
    assertEquals(0, pressed.getStrongRedstonePower(null, BlockPos.ORIGIN, side));
  }

  @ParameterizedTest(name = "{0} facing {1}, pressed {2}")
  @MethodSource("placements")
  @DisplayName("the outline in every placement is the doorbell's own, not a button's")
  void outlineIsTheDoorbells(final BlockFace face, final Direction facing, final boolean pressed) {
    final BlockState state =
        DOORBELL
            .getDefaultState()
            .with(ButtonBlock.FACE, face)
            .with(ButtonBlock.FACING, facing)
            .with(ButtonBlock.POWERED, pressed);

    assertEquals(
        DoorbellShapes.of(face, facing, pressed).getBoundingBox(),
        DOORBELL
            .getOutlineShape(state, null, BlockPos.ORIGIN, ShapeContext.absent())
            .getBoundingBox());
  }
}
