package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultFeatureGuard;
import com.grahambartley.heistcraft.vault.world.VaultPieceCells;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePiecesList;
import net.minecraft.structure.StructureStart;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.collection.BoundedRegionArray;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.chunk.AbstractChunkHolder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkGenerationSteps;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.gen.structure.Structure;

public final class VaultFeatureGuardGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String TREASURY = "black_treasury";
  private static final String GATEHOUSE = "vault/black_treasury/gatehouse";
  private static final ChunkPos START = new ChunkPos(40_000, 40_000);
  private static final int REGION_RADIUS = 8;
  private static final BlockState FEATURE = Blocks.BASALT.getDefaultState();
  private static final BlockState VAULT = Blocks.GILDED_BLACKSTONE.getDefaultState();

  private record Site(
      Long2ObjectMap<ProtoChunk> chunks,
      BlockPos held,
      BlockPos above,
      BlockPos free,
      int vaultStep) {

    ChunkPos vaultChunk() {
      return new ChunkPos(held);
    }

    BlockState at(final BlockPos pos) {
      return chunks.get(new ChunkPos(pos).toLong()).getBlockState(pos);
    }
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aNeighboursFeatureNeverWritesIntoOrFloatsAboveAVaultWhicheverGoesFirst(
      TestContext context) {
    for (final boolean vaultFirst : new boolean[] {false, true}) {
      final Site site = site(context.getWorld());
      if (vaultFirst) {
        site.chunks().get(site.vaultChunk().toLong()).setBlockState(site.held(), VAULT, false);
      }
      final ChunkPos neighbour = new ChunkPos(site.vaultChunk().x + 1, site.vaultChunk().z);
      decorate(context.getWorld(), site, neighbour, site.vaultStep() + 1);
      context.assertTrue(
          site.at(site.held()).equals(vaultFirst ? VAULT : Blocks.AIR.getDefaultState()),
          "A neighbour's feature wrote into the vault, vault first " + vaultFirst);
      context.assertTrue(
          site.at(site.above()).isAir(),
          "A feature cut at the vault went on above it in the same column and floats");
      context.assertTrue(
          site.at(site.free()).equals(FEATURE),
          "A neighbour's feature was kept from a column the vault does not hold");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aVaultsOwnChunkKeepsItFromEarlierStepsOnly(TestContext context) {
    final Site earlier = site(context.getWorld());
    decorate(context.getWorld(), earlier, earlier.vaultChunk(), earlier.vaultStep() - 1);
    context.assertTrue(
        earlier.at(earlier.held()).isAir(), "An earlier step wrote into the vault's own cells");
    final Site same = site(context.getWorld());
    decorate(context.getWorld(), same, same.vaultChunk(), same.vaultStep());
    context.assertTrue(
        same.at(same.held()).equals(FEATURE),
        "A feature in the vault's own step was kept out, though it decorates over the vault");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theVaultItselfStillPlacesWhileItsChunkIsDecorated(TestContext context) {
    final ServerWorld world = context.getWorld();
    final Site site = site(world);
    final ChunkRegion region = region(world, site, site.vaultChunk());
    VaultFeatureGuard.decorate(
        region, () -> region.setBlockState(site.held(), VAULT, Block.NOTIFY_LISTENERS));
    context.assertTrue(site.at(site.held()).equals(VAULT), "The vault could not place its block");
    context.complete();
  }

  private static void decorate(
      final ServerWorld world, final Site site, final ChunkPos centre, final int step) {
    final ChunkRegion region = region(world, site, centre);
    VaultFeatureGuard.decorate(
        region,
        () ->
            VaultFeatureGuard.place(
                step,
                () -> {
                  region.setBlockState(site.held(), FEATURE, Block.NOTIFY_LISTENERS);
                  region.setBlockState(site.above(), FEATURE, Block.NOTIFY_LISTENERS);
                  region.setBlockState(site.free(), FEATURE, Block.NOTIFY_LISTENERS);
                  return true;
                }));
  }

  private static Site site(final ServerWorld world) {
    final Structure structure = VaultStructureRig.structure(world, TREASURY);
    final StructurePiece gatehouse =
        VaultStructureRig.layout(world, GATEHOUSE, START, 0L, 128).pieces().getFirst();
    final StructureStart start =
        new StructureStart(structure, START, 0, new StructurePiecesList(List.of(gatehouse)));
    final Long2ObjectMap<ProtoChunk> chunks = new Long2ObjectOpenHashMap<>();
    final BlockBox box = gatehouse.getBoundingBox();
    for (int x = START.x - 2 * REGION_RADIUS; x <= START.x + 2 * REGION_RADIUS; x++) {
      for (int z = START.z - 2 * REGION_RADIUS; z <= START.z + 2 * REGION_RADIUS; z++) {
        final ProtoChunk chunk =
            new ProtoChunk(
                new ChunkPos(x, z),
                UpgradeData.NO_UPGRADE_DATA,
                world,
                world.getRegistryManager().get(RegistryKeys.BIOME),
                null);
        if (box.intersectsXZ(x << 4, z << 4, (x << 4) + 15, (z << 4) + 15)) {
          chunk.addStructureReference(structure, START.toLong());
        }
        chunks.put(ChunkPos.toLong(x, z), chunk);
      }
    }
    chunks.get(START.toLong()).setStructureStart(structure, start);
    final Predicate<BlockPos> cells =
        VaultPieceCells.of(
            gatehouse,
            world.getStructureTemplateManager(),
            (x, y, z) -> Blocks.AIR.getDefaultState());
    final BlockPos held =
        BlockPos.stream(box)
            .filter(cells)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("The gatehouse holds no cells"))
            .toImmutable();
    final BlockPos above = held.withY(box.getMaxY() + 1);
    return new Site(
        chunks, held, above, above.east(), structure.getFeatureGenerationStep().ordinal());
  }

  private static ChunkRegion region(
      final ServerWorld world, final Site site, final ChunkPos centre) {
    final BoundedRegionArray<AbstractChunkHolder> holders =
        BoundedRegionArray.create(
            centre.x,
            centre.z,
            REGION_RADIUS,
            (x, z) -> holder(site.chunks().get(ChunkPos.toLong(x, z))));
    return new ChunkRegion(
        world,
        holders,
        ChunkGenerationSteps.GENERATION.get(ChunkStatus.FEATURES),
        site.chunks().get(centre.toLong()));
  }

  private static AbstractChunkHolder holder(final Chunk chunk) {
    return new AbstractChunkHolder(chunk.getPos()) {
      @Override
      public Chunk getUncheckedOrNull(final ChunkStatus status) {
        return chunk;
      }

      @Override
      public int getLevel() {
        return 0;
      }

      @Override
      public int getCompletedLevel() {
        return 0;
      }
    };
  }
}
