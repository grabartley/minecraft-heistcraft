package com.grahambartley.heistcraft.door;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class OpenDoorHandlerTest {

  private static final BlockPos POS = new BlockPos(4, 64, 7);

  private static DoorBlock doorOf(final BlockSetType blockSetType) {
    return new DoorBlock(blockSetType, AbstractBlock.Settings.create()) {};
  }

  private final OpenDoorHandler handler = new OpenDoorHandler();

  private World world;

  @BeforeEach
  void setUp() {
    world = mock(World.class);
    when(world.getRandom()).thenReturn(Random.create(1L));
  }

  private DoorInteractionContext contextFor(final BlockState state) {
    return new DoorInteractionContext(world, POS, state, null, null);
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  @DisplayName("a hand-openable door toggles to the opposite open state")
  void togglesOpenState(final boolean initiallyOpen) {
    final BlockState state =
        doorOf(BlockSetType.OAK).getDefaultState().with(DoorBlock.OPEN, initiallyOpen);

    final ActionResult result = handler.handle(contextFor(state));

    assertEquals(ActionResult.SUCCESS, result);
    verify(world).setBlockState(eq(POS), eq(state.with(DoorBlock.OPEN, !initiallyOpen)), anyInt());
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  @DisplayName("toggling emits the matching game event so sculk and mobs hear the door")
  void emitsGameEvent(final boolean initiallyOpen) {
    final BlockState state =
        doorOf(BlockSetType.OAK).getDefaultState().with(DoorBlock.OPEN, initiallyOpen);

    handler.handle(contextFor(state));

    verify(world)
        .emitGameEvent(
            isNull(Entity.class),
            eq(initiallyOpen ? GameEvent.BLOCK_CLOSE : GameEvent.BLOCK_OPEN),
            eq(POS));
  }

  @Test
  @DisplayName("opening a door plays its open sound to nearby players")
  void playsOpenSound() {
    final DoorBlock door = doorOf(BlockSetType.OAK);

    handler.handle(contextFor(door.getDefaultState()));

    verify(world)
        .playSound(
            isNull(Entity.class),
            eq(POS),
            eq(BlockSetType.OAK.doorOpen()),
            eq(SoundCategory.BLOCKS),
            eq(1.0f),
            anyFloat());
  }

  @Test
  @DisplayName("a door that cannot be opened by hand is left unclaimed, matching an iron door")
  void handOperationRefusedPasses() {
    final BlockState state = doorOf(BlockSetType.IRON).getDefaultState();

    final ActionResult result = handler.handle(contextFor(state));

    assertEquals(ActionResult.PASS, result);
    verify(world, never()).setBlockState(any(), any(), anyInt());
  }

  @Test
  @DisplayName("a block that is not a door is left to whatever handles it next")
  void nonDoorPasses() {
    final BlockState state = new Block(AbstractBlock.Settings.create()).getDefaultState();

    final ActionResult result = handler.handle(contextFor(state));

    assertEquals(ActionResult.PASS, result);
    verify(world, never()).setBlockState(any(), any(), anyInt());
  }
}
