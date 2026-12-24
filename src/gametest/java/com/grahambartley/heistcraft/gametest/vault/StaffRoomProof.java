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
import net.minecraft.block.PaneBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

final class StaffRoomProof {

  private static final int AROUND = 4;
  private static final List<String> DOORS = List.of("_door", "_shutter");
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
    for (final StaffRoom room : site.staffRooms()) {
      context.assertTrue(
          hasAReason(world, site, room), name + "no barracks or vault door in " + room.box());
    }
    site.staffRooms().forEach(room -> noWalkCrosses(context, name, site, room));
  }

  private static boolean hasAReason(
      final ServerWorld world, final VaultSite site, final StaffRoom room) {
    return site.fixtures(VaultFixture.BARRACKS).stream().anyMatch(room::contains)
        || site.fixtures(VaultFixture.SEALED_DOOR).stream()
            .map(origin -> DoorStructures.at(world, origin).orElseThrow())
            .anyMatch(
                door ->
                    Stream.of(door.facing(), door.facing().getOpposite())
                        .map(door.origin()::offset)
                        .anyMatch(side -> site.warded(side) && room.contains(side)));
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
      context.assertTrue(
          site.staffOnly(one) == site.warded(one),
          name + "the inside of the vault door should be the warded side at " + cell);
      inside += site.staffOnly(one) ? 1 : -1;
    }
    context.assertTrue(
        Math.abs(inside) == door.positions().size(), name + "vault door leads both ways");
  }

  private static void noWalkCrosses(
      final TestContext context, final String name, final VaultSite site, final StaffRoom room) {
    final BlockPos corner =
        new BlockPos(room.box().getMinX(), room.box().getMinY(), room.box().getMinZ());
    final BlockBox around =
        room.box().offset(-corner.getX(), -corner.getY(), -corner.getZ()).expand(AROUND);
    final Walker walker =
        new Walker(withDoorsShut(context.getWorld(), corner, around), Body.PLAYER, Stride.WALK);
    final List<int[]> inside = new ArrayList<>();
    final List<int[]> outside = new ArrayList<>();
    BlockPos.stream(around.expand(-1))
        .filter(pos -> walker.standsIn(pos.getX(), pos.getY(), pos.getZ()))
        .forEach(
            pos ->
                (site.staffOnly(pos.add(corner)) ? inside : outside)
                    .add(new int[] {pos.getX(), pos.getY(), pos.getZ()}));
    final WalkMap fromInside = walker.from(inside);
    final WalkMap fromOutside = walker.from(outside);
    int walkedInside = 0;
    int walkedOutside = 0;
    for (final BlockPos pos : BlockPos.stream(around).map(BlockPos::toImmutable).toList()) {
      final boolean reachedInside = fromInside.reaches(pos.getX(), pos.getY(), pos.getZ());
      final boolean reachedOutside = fromOutside.reaches(pos.getX(), pos.getY(), pos.getZ());
      if (site.staffOnly(pos.add(corner))) {
        context.assertFalse(
            reachedOutside,
            name + "a player outside with the doors shut counts as inside at " + pos.add(corner));
        walkedInside += reachedInside ? 1 : 0;
      } else {
        context.assertFalse(
            reachedInside && !windowBetween(context.getWorld(), site, pos.add(corner)),
            name + "a player shut in the room counts as outside at " + pos.add(corner));
        walkedOutside += reachedOutside ? 1 : 0;
      }
    }
    context.assertTrue(walkedInside > 0, name + "nobody walked in the room at " + room.box());
    context.assertTrue(walkedOutside > 0, name + "nobody walked around " + room.box());
  }

  private static boolean windowBetween(
      final ServerWorld world, final VaultSite site, final BlockPos pos) {
    return world.getBlockState(pos).getBlock() instanceof PaneBlock
        && Stream.of(Direction.EAST, Direction.SOUTH)
            .anyMatch(
                way ->
                    site.staffOnly(pos.offset(way)) != site.staffOnly(pos.offset(way, -1))
                        && world.isAir(pos.offset(way))
                        && world.isAir(pos.offset(way, -1)));
  }

  private static AuditGrid withDoorsShut(
      final ServerWorld world, final BlockPos corner, final BlockBox box) {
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
              final AuditCell cell = CELLS.of(world.getBlockState(pos.add(corner)));
              final boolean doorway = DOORS.stream().anyMatch(cell::named);
              grid.put(pos.getX(), pos.getY(), pos.getZ(), doorway ? AuditCell.WALL : cell);
            });
    return grid;
  }
}
