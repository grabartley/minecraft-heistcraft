package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class VaultSitesGameTest implements FabricGameTest {

  private static final String SITES = "sites";
  private static final String TYPE = "type";

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = "vault-sites", tickLimit = 40)
  public void aSiteWhoseVaultTypeIsGoneIsDroppedOnLoad(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final NbtCompound saved =
        VaultSites.of(world).writeNbt(new NbtCompound(), world.getRegistryManager());
    final NbtList sites = saved.getList(SITES, NbtElement.COMPOUND_TYPE);
    for (int i = 0; i < sites.size(); i++) {
      final NbtCompound site = sites.getCompound(i);
      if (site.getLong("key") == rig.site().key()) {
        site.putString(TYPE, "heistcraft:lighthouse");
      }
    }
    final VaultSites read = VaultSites.read(saved, world.getRegistryManager());
    context.assertTrue(
        read.byKey(rig.site().key()).isEmpty(), "A site naming a missing type should be dropped");
    context.assertTrue(
        VaultSites.read(
                VaultSites.of(world).writeNbt(new NbtCompound(), world.getRegistryManager()),
                world.getRegistryManager())
            .byKey(rig.site().key())
            .isPresent(),
        "A site naming a shipped type should load");
    rig.finish();
  }
}
