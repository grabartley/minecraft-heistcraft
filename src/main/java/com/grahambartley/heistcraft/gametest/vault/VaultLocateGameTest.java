package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.world.VaultLocate;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;

public final class VaultLocateGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);

  private static RegistryEntryList<Structure> everyStructure(final TestContext context) {
    final List<RegistryEntry<Structure>> all =
        context
            .getWorld()
            .getRegistryManager()
            .get(RegistryKeys.STRUCTURE)
            .streamEntries()
            .map(entry -> (RegistryEntry<Structure>) entry)
            .toList();
    return RegistryEntryList.of(all);
  }

  private static long vaults(
      final RegistryEntryList<Structure> structures, final RegistryKey<VaultType> type) {
    return structures.stream()
        .filter(
            entry -> entry.value() instanceof VaultStructure vault && vault.vaultKey().equals(type))
        .count();
  }

  private static long others(final RegistryEntryList<Structure> structures) {
    return structures.stream().filter(entry -> !(entry.value() instanceof VaultStructure)).count();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aSearchKeepsItsListWhenEveryVaultGenerates(final TestContext context) {
    final RegistryEntryList<Structure> all = everyStructure(context);
    context.assertTrue(VaultLocate.searchable(all, ON) == all, "The list is handed back as is");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aSearchDropsEveryVaultWhenVaultsAreOff(final TestContext context) {
    final RegistryEntryList<Structure> all = everyStructure(context);
    final RegistryEntryList<Structure> kept =
        VaultLocate.searchable(all, ON.withVaultsEnabled(false));
    for (final RegistryKey<VaultType> type :
        VaultTypes.all(context.getWorld().getRegistryManager()).keySet()) {
      context.assertTrue(vaults(all, type) > 0, type + " is registered");
      context.assertTrue(vaults(kept, type) == 0, type + " is not searched for");
    }
    context.assertTrue(others(kept) == others(all), "Other structures are still searched for");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aSearchDropsOnlyTheVaultThatIsOff(final TestContext context) {
    final RegistryEntryList<Structure> all = everyStructure(context);
    final RegistryEntryList<Structure> kept =
        VaultLocate.searchable(all, ON.withMintEnabled(false));
    context.assertTrue(vaults(kept, VaultTypes.MINT) == 0, "The Mint is not searched for");
    context.assertTrue(
        vaults(kept, VaultTypes.BANK) == vaults(all, VaultTypes.BANK), "The Bank still is");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void locateFindsNoVaultWhenVaultsAreOff(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RegistryEntryList<Structure> vaultsOnly =
        RegistryEntryList.of(
            everyStructure(context).stream()
                .filter(entry -> entry.value() instanceof VaultStructure)
                .toList());
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withVaults(original.vaults().withVaultsEnabled(false)));
      context.assertTrue(
          world
                  .getChunkManager()
                  .getChunkGenerator()
                  .locateStructure(
                      world, vaultsOnly, context.getAbsolutePos(BlockPos.ORIGIN), 100, false)
              == null,
          "A search for vaults that cannot generate finds nothing");
    } finally {
      service.update(original);
    }
    context.complete();
  }
}
