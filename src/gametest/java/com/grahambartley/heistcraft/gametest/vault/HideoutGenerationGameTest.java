package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.fence.Hideout;
import com.grahambartley.heistcraft.fence.Hideouts;
import com.grahambartley.heistcraft.gametest.AuditWorld;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureSetKeys;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.structure.Structure;

public final class HideoutGenerationGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int TICK_LIMIT = 200_000;
  private static final int VILLAGES_PER_STYLE = 4;
  private static final int LAST_RING = 60;
  private static final String ZOMBIE_TOWN = "zombie";

  @GameTest(templateName = TEMPLATE, batchId = "hideout-generation", tickLimit = TICK_LIMIT)
  public void everyStyleOfVillageHoldsOneHideoutAtFullChance(final TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final ServerWorld world = AuditWorld.OVERWORLD.of(context.getWorld().getServer());
    service.update(
        original
            .withVaults(original.vaults().withVaultsEnabled(true))
            .withFence(original.fence().withFenceEnabled(true).withHideoutChance(100)));
    try {
      final Map<Hideout, List<StructureStart>> villages = villages(world);
      villages.forEach(
          (style, starts) -> {
            context.assertTrue(
                starts.size() == VILLAGES_PER_STYLE,
                style + " found only " + starts.size() + " real villages");
            for (final StructureStart start : starts) {
              context.assertTrue(
                  houses(start) == 1 && Hideouts.heldBy(start),
                  style
                      + " village at "
                      + start.getPos()
                      + " has "
                      + houses(start)
                      + " hideout houses, den placed: "
                      + Hideouts.heldBy(start));
            }
          });
    } finally {
      service.update(original);
    }
    context.complete();
  }

  private static long houses(final StructureStart start) {
    return start.getChildren().stream().filter(Hideouts::isHideoutPiece).count();
  }

  private static Map<Hideout, List<StructureStart>> villages(final ServerWorld world) {
    final Map<Hideout, List<StructureStart>> found = new EnumMap<>(Hideout.class);
    for (final Hideout style : Hideout.values()) {
      found.put(style, new ArrayList<>());
    }
    final RandomSpreadStructurePlacement placement =
        (RandomSpreadStructurePlacement)
            world
                .getRegistryManager()
                .get(RegistryKeys.STRUCTURE_SET)
                .get(StructureSetKeys.VILLAGES)
                .placement();
    final int size = placement.getSpacing();
    for (int ring = 0; ring < LAST_RING && !complete(found); ring++) {
      for (int x = -ring; x <= ring; x++) {
        for (int z = -ring; z <= ring; z++) {
          if (Math.max(Math.abs(x), Math.abs(z)) == ring) {
            cell(world, placement.getStartChunk(world.getSeed(), x * size, z * size), found);
          }
        }
      }
    }
    return found;
  }

  private static boolean complete(final Map<Hideout, List<StructureStart>> found) {
    return found.values().stream().allMatch(starts -> starts.size() >= VILLAGES_PER_STYLE);
  }

  private static void cell(
      final ServerWorld world,
      final ChunkPos chunk,
      final Map<Hideout, List<StructureStart>> found) {
    for (final Hideout style : Hideout.values()) {
      if (found.get(style).size() < VILLAGES_PER_STYLE) {
        startAt(world, style, chunk)
            .filter(HideoutGenerationGameTest::isLivingVillage)
            .ifPresent(found.get(style)::add);
      }
    }
  }

  private static Optional<StructureStart> startAt(
      final ServerWorld world, final Hideout style, final ChunkPos chunk) {
    final Structure structure =
        world
            .getRegistryManager()
            .get(RegistryKeys.STRUCTURE)
            .get(Identifier.ofVanilla("village_" + style.name().toLowerCase(Locale.ROOT)));
    final ServerChunkManager manager = world.getChunkManager();
    final ChunkGenerator generator = manager.getChunkGenerator();
    final StructureStart start =
        structure.createStructureStart(
            world.getRegistryManager(),
            generator,
            generator.getBiomeSource(),
            manager.getNoiseConfig(),
            world.getStructureTemplateManager(),
            world.getSeed(),
            chunk,
            0,
            world,
            structure.getValidBiomes()::contains);
    return start.hasChildren() ? Optional.of(start) : Optional.empty();
  }

  private static boolean isLivingVillage(final StructureStart start) {
    final PoolStructurePiece centre = (PoolStructurePiece) start.getChildren().getFirst();
    return !templatePath(centre).contains(ZOMBIE_TOWN);
  }

  private static String templatePath(final PoolStructurePiece piece) {
    return ((SinglePoolElementAccessor) (SinglePoolElement) piece.getPoolElement())
        .heistCraft$location()
        .left()
        .orElseThrow()
        .getPath();
  }
}
