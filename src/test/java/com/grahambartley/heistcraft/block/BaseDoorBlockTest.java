package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.door.DoorInteractionContext;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BaseDoorBlockTest {

  private static final BlockPos POS = new BlockPos(1, 2, 3);

  private static BaseDoorBlock doorWith(final DoorInteractionPipeline pipeline) {
    return new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create(), pipeline);
  }

  @Test
  @DisplayName("a door built without a pipeline still opens, matching vanilla out of the box")
  void defaultsToTheStandardPipeline() {
    final BaseDoorBlock door =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());

    assertSame(DoorInteractionPipeline.STANDARD, door.getInteractionPipeline());
  }

  @Test
  @DisplayName("a fresh door is closed and unpowered like a vanilla door")
  void defaultStateMatchesVanilla() {
    final BlockState state = doorWith(DoorInteractionPipeline.STANDARD).getDefaultState();

    assertFalse(state.get(DoorBlock.OPEN));
    assertFalse(state.get(DoorBlock.POWERED));
  }

  @ParameterizedTest
  @ValueSource(strings = {"SUCCESS", "CONSUME", "FAIL", "PASS"})
  @DisplayName("using the door returns whatever the interaction pipeline decided")
  void useReturnsThePipelineResult(final String resultName) {
    final ActionResult expected = ActionResult.valueOf(resultName);
    final BaseDoorBlock door = doorWith(DoorInteractionPipeline.of(context -> expected));

    assertEquals(expected, door.onUse(door.getDefaultState(), null, POS, null, null));
  }

  @Test
  @DisplayName("the pipeline receives the position and state of the door that was used")
  void useHandsThePipelineTheClickedDoor() {
    final AtomicReference<DoorInteractionContext> captured = new AtomicReference<>();
    final BaseDoorBlock door =
        doorWith(
            DoorInteractionPipeline.of(
                context -> {
                  captured.set(context);
                  return ActionResult.SUCCESS;
                }));
    final BlockState state = door.getDefaultState();

    door.onUse(state, null, POS, null, null);

    assertEquals(POS, captured.get().pos());
    assertSame(state, captured.get().state());
  }

  @Test
  @DisplayName("a subclass supplying only its block set type inherits every door behaviour")
  void subclassNeedsOnlyItsBlockSetType() {
    final BaseDoorBlock spruce =
        new AnimatedLeafDoorBlock(BlockSetType.SPRUCE, AbstractBlock.Settings.create()) {};

    assertSame(BlockSetType.SPRUCE, spruce.getBlockSetType());
    assertSame(DoorInteractionPipeline.STANDARD, spruce.getInteractionPipeline());
    assertFalse(spruce.getDefaultState().get(DoorBlock.OPEN));
  }

  @Test
  @DisplayName("as a structure block, a door reports the block set type it was built with")
  void reportsItsBlockSetTypeAsAStructureBlock() {
    final StructureBlock iron =
        new AnimatedLeafDoorBlock(BlockSetType.IRON, AbstractBlock.Settings.create()) {};

    assertSame(BlockSetType.IRON, iron.blockSetType());
  }

  @Test
  @DisplayName("a plain door leaves its open and close sound to its block set")
  void aPlainDoorUsesItsBlockSetSound() {
    assertFalse(
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())
            .soundsItsOwnMovement());
  }
}
