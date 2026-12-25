package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorLeafSplit;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.LeafSweeps;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class VaultTestRig {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final BlockPos SHELL = new BlockPos(1, 1, 4);
  public static final BlockPos FAR_SHELL = new BlockPos(7, 2, 4);
  public static final BlockPos OUTSIDE = new BlockPos(4, 1, 2);
  public static final BlockPos INSIDE = new BlockPos(4, 1, 7);
  public static final BlockPos WARD_MIN = new BlockPos(0, 0, 5);
  public static final BlockPos WARD_MAX = new BlockPos(8, 7, 8);
  public static final BlockPos ENTRANCE = new BlockPos(4, 1, 0);
  private static final int DOOR_WIDTH = 2;
  private static final int DOOR_HEIGHT = 3;
  private static final double FAR_AWAY = 1_000.0;
  private static final int BARRACKS_REACH = 1;
  private static final int SITE_KEY_BASE = 2_000_000;
  private static final int SITE_KEY_SPREAD = 1_000_000;

  private final TestContext context;
  private final DoorStructure door;
  private final long key;

  private VaultTestRig(final TestContext context, final DoorStructure door, final long key) {
    this.context = context;
    this.door = door;
    this.key = key;
  }

  public static VaultTestRig build(
      final TestContext context, final RegistryKey<VaultType> type, final LockMetal metal) {
    final ServerWorld world = context.getWorld();
    final BlockPos origin =
        DoorTestSupport.buildWall(context, Direction.NORTH, DOOR_WIDTH, DOOR_HEIGHT);
    swapWallForShell(context);
    final DoorStructure placed =
        SealedDoors.place(
            world,
            new DoorStructure(
                context.getAbsolutePos(origin),
                Direction.NORTH,
                DOOR_WIDTH,
                DOOR_HEIGHT,
                DoorLeafSplit.leftLeafWidth(DOOR_WIDTH, false)),
            metal);
    final BlockBox ward =
        BlockBox.create(context.getAbsolutePos(WARD_MIN), context.getAbsolutePos(WARD_MAX));
    final BlockBox bounds =
        BlockBox.create(context.getAbsolutePos(BlockPos.ORIGIN), context.getAbsolutePos(WARD_MAX));
    final int unique = ThreadLocalRandom.current().nextInt(SITE_KEY_SPREAD);
    final VaultSite site =
        VaultSite.fresh(
                new ChunkPos(SITE_KEY_BASE + unique, SITE_KEY_BASE),
                type,
                bounds,
                List.of(ward),
                context.getAbsolutePos(ENTRANCE))
            .withFixture(VaultFixture.SEALED_DOOR, placed.origin())
            .withStaffRooms(List.of(roomFilling(ward)));
    VaultSites.of(world).put(site.withRun(site.run().withLastInside(world.getTime())));
    return new VaultTestRig(context, placed, site.key());
  }

  private static void swapWallForShell(final TestContext context) {
    final Block shell = VaultBlocks.shell("reinforced_stone_bricks");
    for (int across = -DoorTestSupport.WALL_REACH; across <= DoorTestSupport.WALL_REACH; across++) {
      for (int row = 0; row < DoorTestSupport.WALL_HEIGHT; row++) {
        final BlockPos pos = DoorTestSupport.WALL_CENTRE.east(across).up(row);
        if (context.getBlockState(pos).isOf(Blocks.STONE)) {
          context.setBlockState(pos, shell);
        }
      }
    }
  }

  public DoorStructure door() {
    return door;
  }

  public VaultSite site() {
    return VaultSites.of(context.getWorld()).byKey(key).orElseThrow();
  }

  public VaultTestRig with(final VaultFixture fixture, final BlockPos relative) {
    final BlockPos absolute = context.getAbsolutePos(relative);
    VaultSites.of(context.getWorld()).update(key, site -> site.withFixture(fixture, absolute));
    return this;
  }

  public VaultTestRig withinBounds(final BlockPos from, final BlockPos to) {
    final BlockBox bounds =
        BlockBox.create(context.getAbsolutePos(from), context.getAbsolutePos(to));
    final VaultSites sites = VaultSites.of(context.getWorld());
    final VaultSite site = site();
    sites.remove(key);
    sites.put(
        new VaultSite(
            key,
            site.type(),
            bounds,
            site.wards(),
            site.entrance(),
            site.fixtures(),
            site.run(),
            site.shift(),
            site.runs(),
            site.rooms(),
            site.sockets(),
            site.staffRooms()));
    return this;
  }

  public VaultTestRig withBarracks(final BlockPos relative) {
    final StaffRoom room =
        roomFilling(new BlockBox(context.getAbsolutePos(relative)).expand(BARRACKS_REACH));
    VaultSites.of(context.getWorld())
        .update(
            key,
            site ->
                site.withStaffRooms(
                    Stream.concat(site.staffRooms().stream(), Stream.of(room)).toList()));
    return with(VaultFixture.BARRACKS, relative);
  }

  public VaultTestRig withoutStaffRooms() {
    VaultSites.of(context.getWorld()).update(key, site -> site.withStaffRooms(List.of()));
    return this;
  }

  private static StaffRoom roomFilling(final BlockBox box) {
    return StaffRoom.of(BlockPos.stream(box).map(BlockPos::toImmutable).toList());
  }

  public void heatTo(final int heat) {
    VaultHeat.setHeat(context.getWorld(), site(), heat);
  }

  public void spendInside(final int seconds, final ServerPlayerEntity... players) {
    final List<UUID> ids = Stream.of(players).map(ServerPlayerEntity::getUuid).toList();
    for (int second = 0; second < seconds; second++) {
      VaultSites.of(context.getWorld()).updateRun(key, run -> run.withWardSecond(ids));
    }
  }

  public void remove() {
    VaultSites.of(context.getWorld()).remove(key);
  }

  public void rearmAwayFrom(final ServerPlayerEntity robber) {
    robber.refreshPositionAndAngles(
        robber.getX() + FAR_AWAY, robber.getY(), robber.getZ(), 0.0f, 0.0f);
    final ServerWorld world = context.getWorld();
    final VaultSite site = site();
    world
        .getPlayers(player -> site.nearby(player.getBlockPos()))
        .forEach(player -> ConnectedTestPlayer.leaveWithoutFinishing(context, player));
    VaultRestoration.rearm(world, site);
  }

  public void finish(final ServerPlayerEntity... players) {
    remove();
    for (final ServerPlayerEntity player : players) {
      ConnectedTestPlayer.leaveWithoutFinishing(context, player);
    }
    context.complete();
  }

  public boolean isShut() {
    return !DoorStructureToggle.isOpen(context.getWorld(), door);
  }

  public DoorLock lock() {
    return DoorLocks.store(context.getWorld()).get(door.origin()).orElseThrow();
  }

  public void use(final ServerPlayerEntity player) {
    final BlockPos pos = door.origin();
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(pos), Direction.NORTH, pos, false));
  }

  public BlockPos clearOfTheSwing() {
    final int rowZ = 6;
    for (int x = 2; x <= 7; x++) {
      final BlockPos pos = context.getAbsolutePos(new BlockPos(x, 1, rowZ));
      if (!LeafSweeps.swing(door, 0).expand(1.0).contains(Vec3d.ofBottomCenter(pos))) {
        return new BlockPos(x, 1, rowZ);
      }
    }
    throw new IllegalStateException("No room beside the door");
  }

  public void assertSealed() {
    final ServerWorld world = context.getWorld();
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          SealedDoors.isSealed(world.getBlockState(pos)), "Sealed door cell gone at " + pos);
    }
    context.assertTrue(isShut(), "The sealed door should be shut");
    context.assertTrue(lock().locked(), "The sealed door should be locked");
    final Block shell = VaultBlocks.shell("reinforced_stone_bricks");
    context.assertTrue(context.getBlockState(SHELL).isOf(shell), "Shell gone at the near cell");
    context.assertTrue(context.getBlockState(FAR_SHELL).isOf(shell), "Shell gone at the far cell");
  }
}
