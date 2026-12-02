package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;

public final class BankFailsafe implements VaultFailsafe {

  private final FluidRise cistern = FluidRise.water();

  @Override
  public void onAlarm(final ServerWorld world, final VaultSite site) {
    ShaftCage.drop(world, site);
  }

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    final List<BlockBox> lowest =
        site.wards().stream().min(Comparator.comparingInt(BlockBox::getMinY)).stream().toList();
    cistern.rise(world, site, lowest, elapsedTicks);
  }

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    ShaftCage.liftIn(world, site, chunk);
    cistern.drainIn(world, site, chunk);
  }
}
