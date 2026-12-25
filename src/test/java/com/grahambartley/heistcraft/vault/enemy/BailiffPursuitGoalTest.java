package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BailiffPursuitGoalTest {

  private static final BlockPos POST = new BlockPos(0, 64, 0);

  @ParameterizedTest(name = "{0} blocks from his post, on a shift change {1}: goes back {2}")
  @CsvSource({"12, false, true", "12, true, false", "0, false, false", "0, true, false"})
  @DisplayName("he goes back to his post unless a shift change has taken him off it")
  void goesBackToHisPost(final int away, final boolean onShiftChange, final boolean goesBack) {
    final BailiffEntity bailiff = mock(BailiffEntity.class);
    final ServerWorld world = mock(ServerWorld.class);
    when(bailiff.getWorld()).thenReturn(world);
    when(bailiff.getUuid()).thenReturn(UUID.randomUUID());
    when(bailiff.site()).thenReturn(Optional.empty());
    when(bailiff.post()).thenReturn(POST);
    when(bailiff.getBlockPos()).thenReturn(POST.east(away));
    when(bailiff.shiftBreak())
        .thenReturn(onShiftChange ? Optional.of(new ShiftBreak(0L)) : Optional.empty());
    assertEquals(goesBack, new BailiffPursuitGoal(bailiff).canStart());
  }
}
