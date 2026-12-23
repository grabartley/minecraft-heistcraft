package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

final class FixtureReset {

  private static final List<VaultFixture> RESET =
      List.of(
          VaultFixture.DEPOSIT_BOX,
          VaultFixture.LOCKER,
          VaultFixture.CREW_BOX,
          VaultFixture.TWIN_KEYHOLE);

  private FixtureReset() {}

  static Stream<ChunkPos> chunks(final VaultSite site) {
    return Stream.concat(places(site), site.fixtures(VaultFixture.RESCUE_BOX).stream())
        .map(ChunkPos::new)
        .distinct();
  }

  static void reset(final ServerWorld world, final VaultSite site) {
    places(site).forEach(pos -> reset(world, site, pos));
  }

  private static void reset(final ServerWorld world, final VaultSite site, final BlockPos pos) {
    if (world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box) {
      RescueBoxes.depositLeftovers(world, site, box);
      box.empty();
    }
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof VaultFixtureBlock block) {
      block.found(world, site, pos, state);
    }
  }

  private static Stream<BlockPos> places(final VaultSite site) {
    return RESET.stream().flatMap(fixture -> site.fixtures(fixture).stream());
  }
}
