package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.deed.VaultRetirements;
import com.grahambartley.heistcraft.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.ShellBlock;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.VaultAdoption;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.Structure;

public final class VaultAdoptionGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-adoption";
  private static final int LIMIT = 900;
  private static final int FAR = 1_500_000;
  private static final int QUEUE_CHUNKS = 30;

  private static Optional<ChunkPos> wardChunkOtherThan(final VaultSite site, final ChunkPos start) {
    return site.wards().stream()
        .flatMap(ward -> SiteChunks.of(ward).stream())
        .map(ChunkPos::new)
        .filter(chunk -> !chunk.equals(start))
        .findFirst();
  }

  private static boolean nothingSealedIsLeft(final ServerWorld world, final BlockBox bounds) {
    for (final BlockPos pos :
        BlockPos.iterate(
            bounds.getMinX(),
            bounds.getMinY(),
            bounds.getMinZ(),
            bounds.getMaxX(),
            bounds.getMaxY(),
            bounds.getMaxZ())) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof ShellBlock
          || state.getBlock() instanceof SealedDoorSeedBlock
          || SealedDoors.isSealed(state)) {
        return false;
      }
    }
    return true;
  }

  private static boolean allScanned(final ServerWorld world, final VaultSite site) {
    final VaultSites sites = VaultSites.of(world);
    return SiteChunks.of(site.bounds()).stream().allMatch(sites::scanned);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aWardReachingAnOlderChunkRetiresTheVaultAndLeavesNoShell(TestContext context) {
    final ServerWorld world = context.getWorld();
    final ChunkPos start = new ChunkPos(FAR, FAR);
    final VaultStructureRig rig =
        VaultStructureRig.build(world, "bank_plains", "vault/bank/plains/hall", start, 150, 1L);
    rig.adoptOneChunk();
    final ChunkPos old =
        wardChunkOtherThan(rig.site(), start)
            .orElseThrow(() -> new IllegalStateException("The Bank should cross chunks"));
    rig.forgetReferenceIn(old);
    VaultAdoption.adopt(world, old);
    context.assertTrue(rig.site().run().retired(), "A cut short vault must not stay armed");
    context.assertTrue(!rig.site().warded(rig.site().wards().getFirst().getCenter()), "No ward");
    final VaultSite site = rig.site();
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> allScanned(world, site) && !VaultRetirements.of(world).isRunning(site.key()),
        "The walk over the site should finish",
        () -> {
          context.assertTrue(
              nothingSealedIsLeft(world, site.bounds()), "Nothing unbreakable should stay");
          rig.remove();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aSeedWithNoFloorToSwingOverStillGrowsItsDoor(TestContext context) {
    final BlockPos seed = new BlockPos(2, 3, 2);
    final BlockState state =
        Registries.BLOCK
            .get(Identifier.of(HeistCraft.MOD_ID, "sealed_door_seed"))
            .getDefaultState()
            .with(SealedDoorSeedBlock.FACING, Direction.NORTH)
            .with(SealedDoorSeedBlock.METAL, LockMetal.GOLD);
    context.setBlockState(seed, state);
    final BlockPos door =
        SealedDoors.grow(context.getWorld(), context.getAbsolutePos(seed), state).origin();
    context.assertTrue(SealedDoors.isSealed(context.getWorld().getBlockState(door)), "A door");
    context.assertTrue(
        DoorLocks.store(context.getWorld()).get(door).isPresent(), "A door with its lock");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void aKnownSiteReachesItsChunksWithoutReadingItsStart(TestContext context) {
    final ServerWorld world = context.getWorld();
    final ChunkPos home = new ChunkPos(FAR + 40, FAR);
    final ChunkPos next = new ChunkPos(FAR + 41, FAR);
    final BlockPos corner = home.getStartPos().withY(-60);
    final BlockBox bounds = BlockBox.create(corner, corner.add(20, 4, 4));
    final VaultSite site = VaultSite.fresh(home, VaultTypes.WAYSTATION, bounds, List.of(), corner);
    final VaultSites sites = VaultSites.of(world);
    sites.put(site);
    final Structure structure = VaultStructureRig.structure(world, "waystation_plains");
    final WorldChunk chunk = world.getChunk(home.x, home.z);
    chunk.addStructureReference(structure, site.key());
    VaultAdoption.adopt(world, home);
    TestWaits.when(
        context,
        180,
        () -> sites.scanned(next.toLong()),
        "The next chunk of a known site should be reached",
        () -> {
          sites.remove(site.key());
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void aRequestedChunkBringsItsNeighboursWithIt(TestContext context) {
    final ServerWorld world = context.getWorld();
    final ChunkPos middle = new ChunkPos(FAR + 80, FAR);
    context.assertTrue(!SiteChunks.editable(world, middle), "It should start unloaded");
    SiteChunks.request(world, middle);
    TestWaits.when(
        context,
        180,
        () -> {
          for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
              if (!world.isChunkLoaded(middle.x + x, middle.z + z)) {
                return false;
              }
            }
          }
          return true;
        },
        "A door at the edge of a chunk needs the chunks around it",
        () -> {
          context.assertTrue(SiteChunks.editable(world, middle), "The chunk should be ready");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aRetiredSiteClearsItsDoorSeedsAndGrowsNothing(TestContext context) {
    final ServerWorld world = context.getWorld();
    final ChunkPos home = new ChunkPos(FAR + 120, FAR);
    final BlockPos corner = home.getStartPos().withY(-60);
    final BlockBox bounds = BlockBox.create(corner, corner.add(8, 8, 8));
    final VaultSite fresh = VaultSite.fresh(home, VaultTypes.WAYSTATION, bounds, List.of(), corner);
    final VaultSite site = fresh.withRun(fresh.run().asRetired());
    final VaultSites sites = VaultSites.of(world);
    sites.put(site);
    final WorldChunk chunk = world.getChunk(home.x, home.z);
    chunk.addStructureReference(
        VaultStructureRig.structure(world, "waystation_plains"), site.key());
    final BlockPos sideSeed = corner.add(2, 3, 2);
    final BlockPos doorSeed = corner.add(5, 3, 5);
    world.setBlockState(sideSeed, seed("side_door_seed"));
    world.setBlockState(doorSeed, seed("sealed_door_seed"));
    VaultAdoption.adopt(world, home);
    final boolean sideGone = world.getBlockState(sideSeed).isAir();
    final boolean doorGone = world.getBlockState(doorSeed).isAir();
    sites.remove(site.key());
    context.assertTrue(sideGone, "A side door seed should clear on a retired site");
    context.assertTrue(doorGone, "A sealed door seed should clear on a retired site");
    context.complete();
  }

  private static BlockState seed(final String name) {
    return Registries.BLOCK.get(Identifier.of(HeistCraft.MOD_ID, name)).getDefaultState();
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-adoption-queue", tickLimit = 200)
  public void aLongQueueKeepsAskingForTheChunkAtItsHead(TestContext context) {
    final ServerWorld world = context.getWorld();
    final ChunkPos home = new ChunkPos(FAR + 200, FAR);
    final BlockPos corner = home.getStartPos().withY(-60);
    final BlockBox bounds =
        BlockBox.create(corner, corner.add(QUEUE_CHUNKS * 16 - 1, 4, QUEUE_CHUNKS * 16 - 1));
    final VaultSite site = VaultSite.fresh(home, VaultTypes.WAYSTATION, bounds, List.of(), corner);
    final VaultSites sites = VaultSites.of(world);
    sites.put(site);
    world
        .getChunk(home.x, home.z)
        .addStructureReference(VaultStructureRig.structure(world, "waystation_plains"), site.key());
    VaultAdoption.adopt(world, home);
    final long nextInQueue = ChunkPos.toLong(home.x, home.z + 1);
    TestWaits.when(
        context,
        180,
        () -> sites.scanned(nextInQueue),
        "The head of a long queue should be reached well before the queue comes round again",
        () -> {
          sites.remove(site.key());
          VaultAdoption.forgetQueues();
          context.complete();
        });
  }
}
