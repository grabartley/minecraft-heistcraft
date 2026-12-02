package com.grahambartley.heistcraft.camouflage;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class CamouflageCapture {

  private CamouflageCapture() {}

  public static void capture(final ServerWorld world, final DoorStructure structure) {
    final boolean copiesTinted = ServerConfigHolder.current().camouflage().copiesTinted();
    final Direction across = structure.widthDirection();
    final LookPlan.Surroundings<BlockState> around =
        new LookPlan.Surroundings<>() {
          @Override
          public Optional<BlockState> firstJamb(final int row) {
            return copyAt(structure.posAt(0, row).offset(across.getOpposite()));
          }

          @Override
          public Optional<BlockState> lastJamb(final int row) {
            return copyAt(structure.posAt(structure.width() - 1, row).offset(across));
          }

          @Override
          public Optional<BlockState> lintel(final int column) {
            return copyAt(structure.posAt(column, structure.height()));
          }

          private Optional<BlockState> copyAt(final BlockPos pos) {
            final BlockState state = world.getBlockState(pos);
            return CopyableLooks.allows(state, world, pos, copiesTinted)
                ? Optional.of(state)
                : Optional.empty();
          }
        };
    CamouflageLooks.put(
        world,
        structure,
        LookPlan.plan(
            structure.width(), structure.height(), around, Blocks.STONE.getDefaultState()));
  }
}
