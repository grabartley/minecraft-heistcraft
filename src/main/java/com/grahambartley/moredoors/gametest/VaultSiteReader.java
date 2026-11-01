package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.gametest.audit.AuditCell;
import com.grahambartley.moredoors.gametest.audit.AuditFixture;
import com.grahambartley.moredoors.gametest.audit.AuditGrid;
import com.grahambartley.moredoors.gametest.audit.AuditSite;
import com.grahambartley.moredoors.gametest.audit.GameCells;
import com.grahambartley.moredoors.gametest.audit.PlacedPiece;
import com.grahambartley.moredoors.gametest.audit.Template;
import com.grahambartley.moredoors.gametest.audit.TemplateFiles;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.resource.Resource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

final class VaultSiteReader {

  static final int RING = 12;
  private static final int ABOVE = 12;
  private static final String MOD = "more-doors";

  private final GameCells cells = new GameCells();
  private final Map<String, Template> templates = new HashMap<>();

  private Template template(final ServerWorld world, final String path) {
    return templates.computeIfAbsent(path, key -> load(world, key));
  }

  private static Template load(final ServerWorld world, final String path) {
    final Identifier id = Identifier.of(MOD, "structure/" + path + ".nbt");
    final Resource resource = world.getServer().getResourceManager().getResource(id).orElseThrow();
    try (InputStream in = resource.getInputStream()) {
      return TemplateFiles.parse(path, NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes()));
    } catch (final IOException failure) {
      throw new IllegalStateException("Cannot read " + path, failure);
    }
  }

  AuditSite read(
      final ServerWorld world,
      final String name,
      final VaultSite site,
      final StructureStart start) {
    final BlockBox box = start.getBoundingBox();
    final AuditGrid grid =
        new AuditGrid(
            box.getMinX() - RING,
            Math.max(world.getBottomY(), box.getMinY() - 2),
            box.getMinZ() - RING,
            box.getMaxX() + RING,
            Math.min(world.getTopY() - 1, box.getMaxY() + ABOVE),
            box.getMaxZ() + RING);
    final BlockPos.Mutable pos = new BlockPos.Mutable();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
        for (int y = grid.minY(); y <= grid.maxY(); y++) {
          final BlockState state = world.getBlockState(pos.set(x, y, z));
          if (!state.isAir()) {
            grid.put(x, y, z, cells.of(state));
          }
        }
      }
    }
    return new AuditSite(
            name,
            grid,
            pieces(world, start),
            fixtures(site),
            List.of(),
            List.of(ring(grid)),
            OptionalInt.of(grid.minY()),
            false,
            cells)
        .placedInWorld();
  }

  private List<PlacedPiece> pieces(final ServerWorld world, final StructureStart start) {
    final List<PlacedPiece> pieces = new ArrayList<>();
    for (final StructurePiece piece : start.getChildren()) {
      final PoolStructurePiece pool = (PoolStructurePiece) piece;
      final BlockBox box = pool.getBoundingBox();
      pieces.add(
          new PlacedPiece(
              template(world, VaultSiteSearch.templatePath(pool)),
              pool.getRotation().ordinal(),
              box.getMinX(),
              box.getMinY(),
              box.getMinZ()));
    }
    return pieces;
  }

  private static List<AuditFixture> fixtures(final VaultSite site) {
    final List<AuditFixture> fixtures = new ArrayList<>();
    for (final VaultFixture kind : VaultFixture.values()) {
      for (final BlockPos pos : site.fixtures(kind)) {
        fixtures.add(new AuditFixture(kind, pos.getX(), pos.getY(), pos.getZ()));
      }
    }
    final BlockPos door = site.entrance();
    fixtures.add(new AuditFixture(VaultFixture.ENTRANCE, door.getX(), door.getY(), door.getZ()));
    return fixtures;
  }

  private static List<int[]> ring(final AuditGrid grid) {
    final List<int[]> found = new ArrayList<>();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      standOn(grid, x, grid.minZ(), found);
      standOn(grid, x, grid.maxZ(), found);
    }
    for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
      standOn(grid, grid.minX(), z, found);
      standOn(grid, grid.maxX(), z, found);
    }
    return found;
  }

  private static void standOn(
      final AuditGrid grid, final int x, final int z, final List<int[]> found) {
    for (int y = grid.maxY(); y > grid.minY(); y--) {
      final AuditCell cell = grid.at(x, y, z);
      if (cell.hazard()) {
        return;
      }
      if (cell.hasBody()) {
        found.add(new int[] {x, y + 1, z});
        return;
      }
    }
  }
}
