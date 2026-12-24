package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.audit.AuditCell;
import com.grahambartley.heistcraft.gametest.audit.AuditGrid;
import com.grahambartley.heistcraft.gametest.audit.Body;
import com.grahambartley.heistcraft.gametest.audit.GameCells;
import com.grahambartley.heistcraft.gametest.audit.Stride;
import com.grahambartley.heistcraft.gametest.audit.WalkMap;
import com.grahambartley.heistcraft.gametest.audit.Walker;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

final class StaffRoomProof {

  private static final int AROUND = 4;
  private static final List<String> SHUT_IN_A_DOORWAY =
      List.of("_door", "_trapdoor", "_fence_gate", "_shutter");
  private static final GameCells CELLS = new GameCells();

  private StaffRoomProof() {}

  static void proves(final TestContext context, final String name, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    for (final BlockPos origin : site.fixtures(VaultFixture.SEALED_DOOR)) {
      doorwayParts(context, name, site, DoorStructures.at(world, origin).orElseThrow());
    }
    for (final BlockPos barracks : site.fixtures(VaultFixture.BARRACKS)) {
      context.assertTrue(site.staffOnly(barracks), name + "barracks is open to all: " + barracks);
    }
    Stream.of(VaultFixture.DEPOSIT_BOX, VaultFixture.CREW_BOX)
        .flatMap(kind -> site.fixtures(kind).stream())
        .filter(site::warded)
        .map(box -> box.offset(world.getBlockState(box).get(DepositBoxBlock.FACING)))
        .forEach(
            front ->
                context.assertTrue(
                    site.staffOnly(front), name + "boxes are open to all from " + front));
    site.staffRooms().forEach(room -> noWalkCrosses(context, name, site, room));
  }

  private static void doorwayParts(
      final TestContext context,
      final String name,
      final VaultSite site,
      final DoorStructure door) {
    int inside = 0;
    for (final BlockPos cell : door.positions()) {
      context.assertFalse(site.staffOnly(cell), name + "doorway counts as inside at " + cell);
      final BlockPos one = cell.offset(door.facing());
      final BlockPos other = cell.offset(door.facing().getOpposite());
      context.assertTrue(
          site.staffOnly(one) != site.staffOnly(other),
          name + "one side of the vault door should be inside and one outside at " + cell);
      inside += site.staffOnly(one) ? 1 : -1;
    }
    context.assertTrue(
        Math.abs(inside) == door.positions().size(), name + "vault door leads both ways");
  }

  private static void noWalkCrosses(
      final TestContext context, final String name, final VaultSite site, final StaffRoom room) {
    final AuditGrid grid = withDoorsShut(context.getWorld(), room.box().expand(AROUND));
    final Walker walker = new Walker(grid, Body.PLAYER, Stride.WALK);
    final List<int[]> inside = new ArrayList<>();
    final List<int[]> outside = new ArrayList<>();
    BlockPos.stream(room.box().expand(AROUND - 1))
        .filter(pos -> walker.canStandAt(pos.getX(), pos.getY(), pos.getZ()))
        .forEach(
            pos ->
                (site.staffOnly(pos) ? inside : outside)
                    .add(new int[] {pos.getX(), pos.getY(), pos.getZ()}));
    context.assertFalse(inside.isEmpty(), name + "nobody can stand in the room at " + room.box());
    context.assertFalse(outside.isEmpty(), name + "nothing was checked around " + room.box());
    final WalkMap fromInside = walker.from(inside);
    final WalkMap fromOutside = walker.from(outside);
    for (final BlockPos pos :
        BlockPos.stream(room.box().expand(AROUND)).map(BlockPos::toImmutable).toList()) {
      if (site.staffOnly(pos)) {
        context.assertFalse(
            fromOutside.reaches(pos.getX(), pos.getY(), pos.getZ()),
            name + "a player outside with the doors shut counts as inside at " + pos);
      } else {
        context.assertFalse(
            fromInside.reaches(pos.getX(), pos.getY(), pos.getZ()),
            name + "a player shut in the room counts as outside at " + pos);
      }
    }
  }

  private static AuditGrid withDoorsShut(final ServerWorld world, final BlockBox box) {
    final AuditGrid grid =
        new AuditGrid(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMaxY(),
            box.getMaxZ());
    BlockPos.stream(box)
        .forEach(
            pos -> {
              final AuditCell cell = CELLS.of(world.getBlockState(pos));
              final boolean doorway = SHUT_IN_A_DOORWAY.stream().anyMatch(cell::named);
              grid.put(pos.getX(), pos.getY(), pos.getZ(), doorway ? AuditCell.WALL : cell);
            });
    return grid;
  }
}
