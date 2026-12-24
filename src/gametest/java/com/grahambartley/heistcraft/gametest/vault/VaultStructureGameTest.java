package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.ClerkEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.failsafe.TreasuryChains;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.roll.RoomSpots;
import com.grahambartley.heistcraft.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.ShellBlock;
import com.grahambartley.heistcraft.vault.seal.VaultMarkerBlock;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import com.grahambartley.heistcraft.vault.twin.TwinLayout;
import com.grahambartley.heistcraft.vault.world.Doorstep;
import com.grahambartley.heistcraft.vault.world.VaultBasin;
import com.grahambartley.heistcraft.vault.world.VaultRooms;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import com.grahambartley.heistcraft.vault.world.VaultThreshold;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePiece;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class VaultStructureGameTest implements FabricGameTest {

  private static final String BATCH = "vault-structures";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 400;
  private static final int FAR = 6000;
  private static final int GAP = 40;
  private static final int ROTATIONS = BlockRotation.values().length;
  private static final int SETTLE_TICKS = 40;
  private static final float BLAST = 10.0f;
  private static final int CHAINS = 8;
  private static final int VAULT_TICKS = 5;
  private static final int DOORSTEP_REACH = 5;
  private static final int QUIETLY = Block.NOTIFY_LISTENERS | Block.FORCE_STATE;

  private static final int LOCKERS_PER_BARRACKS = 2;
  private static final int MOST_LOCKERS_PER_BARRACKS = 4;
  private static final int LOCKER_REACH = 8;

  private static final int FEWEST_ROLLED_BOXES = 2;
  private static final int ROLLED_BOX_SPREAD = 2;

  private record Spec(
      RegistryKey<VaultType> type,
      String structure,
      String pool,
      int y,
      int wards,
      int doors,
      int boxes,
      int row) {}

  private static final List<Spec> WAYSTATIONS =
      List.of(
          new Spec(
              VaultTypes.WAYSTATION,
              "waystation_plains",
              "vault/waystation/plains/cabin",
              120,
              1,
              1,
              4,
              0),
          new Spec(
              VaultTypes.WAYSTATION,
              "waystation_taiga",
              "vault/waystation/taiga/cabin",
              120,
              1,
              1,
              4,
              1),
          new Spec(
              VaultTypes.WAYSTATION,
              "waystation_meadow",
              "vault/waystation/meadow/cabin",
              120,
              1,
              1,
              4,
              2));
  private static final List<Spec> CUSTOMS =
      List.of(
          new Spec(
              VaultTypes.CUSTOMS_HOUSE,
              "customs_house_temperate",
              "vault/customs_house/temperate/hall",
              120,
              1,
              1,
              6,
              3),
          new Spec(
              VaultTypes.CUSTOMS_HOUSE,
              "customs_house_cold",
              "vault/customs_house/cold/hall",
              120,
              1,
              1,
              6,
              4));
  private static final List<Spec> MINT =
      List.of(new Spec(VaultTypes.MINT, "mint", "vault/mint/head", 150, 1, 1, 7, 5));
  private static final List<Spec> BANK =
      List.of(
          new Spec(VaultTypes.BANK, "bank_plains", "vault/bank/plains/hall", 150, 3, 3, 17, 6),
          new Spec(VaultTypes.BANK, "bank_desert", "vault/bank/desert/hall", 150, 3, 3, 17, 7),
          new Spec(VaultTypes.BANK, "bank_savanna", "vault/bank/savanna/hall", 150, 3, 3, 17, 8));
  private static final List<Spec> RESERVE =
      List.of(
          new Spec(
              VaultTypes.DEEP_RESERVE, "deep_reserve", "vault/deep_reserve/head", 200, 1, 1, 6, 9));
  private static final List<Spec> TREASURY =
      List.of(
          new Spec(
              VaultTypes.BLACK_TREASURY,
              "black_treasury",
              "vault/black_treasury/gatehouse",
              90,
              1,
              1,
              6,
              10));

  private static void provesAll(final TestContext context, final List<Spec> specs) {
    int step = 0;
    for (final Spec spec : specs) {
      for (final BlockRotation rotation : BlockRotation.values()) {
        context.runAtTick((long) step * VAULT_TICKS, () -> provesOne(context, spec, rotation));
        step++;
      }
    }
    context.runAtTick((long) step * VAULT_TICKS, context::complete);
  }

  private static void provesOne(
      final TestContext context, final Spec spec, final BlockRotation rotation) {
    final ChunkPos chunk = new ChunkPos(FAR + rotation.ordinal() * GAP, FAR + spec.row() * GAP);
    final long seed =
        VaultStructureRig.seedTurned(context.getWorld(), spec.pool(), chunk, rotation);
    final VaultStructureRig rig =
        VaultStructureRig.build(
            context.getWorld(), spec.structure(), spec.pool(), chunk, spec.y(), seed);
    try {
      final VaultSite site = rig.adoptAll();
      proves(context, spec, site);
      StaffRoomProof.proves(context, spec.structure() + " ", site);
      anOlderSaveFindsItsStaffRooms(context, spec, site);
      provesItsOwnFittings(context, spec, site);
      mainDoorLeadsOutside(context, spec, site);
      shortcutsFail(context, site);
    } finally {
      rig.remove();
    }
  }

  private static void anOlderSaveFindsItsStaffRooms(
      final TestContext context, final Spec spec, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    final VaultSite older = site.withStaffRooms(List.of());
    VaultSites.of(world).put(older);
    VaultRooms.forget();
    final VaultSite found = VaultRooms.of(world, older);
    context.assertTrue(
        Set.copyOf(found.staffRooms()).equals(Set.copyOf(site.staffRooms())),
        spec.structure() + " saved without staff rooms did not find them again");
    context.assertTrue(
        VaultSites.of(world).latest(older).staffRooms().equals(found.staffRooms()),
        spec.structure() + " did not save the staff rooms it found");
  }

  private static void lockersBesideEachBarracks(
      final TestContext context, final String name, final VaultSite site) {
    final List<BlockPos> barracks = site.fixtures(VaultFixture.BARRACKS);
    final Map<BlockPos, Integer> lockersBy = new HashMap<>();
    barracks.forEach(post -> lockersBy.put(post, 0));
    for (final BlockPos locker : site.fixtures(VaultFixture.LOCKER)) {
      final BlockPos nearest =
          barracks.stream()
              .min(Comparator.comparingDouble(post -> post.getSquaredDistance(locker)))
              .orElse(null);
      context.assertTrue(
          nearest != null && nearest.getSquaredDistance(locker) <= LOCKER_REACH * LOCKER_REACH,
          name
              + "footlocker at "
              + locker
              + " is more than "
              + LOCKER_REACH
              + " blocks from any barracks");
      lockersBy.merge(nearest, 1, Integer::sum);
    }
    lockersBy.forEach(
        (post, lockers) ->
            context.assertTrue(
                lockers >= LOCKERS_PER_BARRACKS && lockers <= MOST_LOCKERS_PER_BARRACKS,
                name + "barracks at " + post + " has " + lockers + " footlockers"));
  }

  private static void crewBoxesHaveTheirKeyholes(
      final TestContext context, final String name, final VaultSite site) {
    final List<BlockPos> boxes = site.fixtures(VaultFixture.CREW_BOX);
    context.assertTrue(boxes.size() == 1, name + "has " + boxes.size() + " crew boxes");
    for (final BlockPos box : boxes) {
      final BlockState state = context.getWorld().getBlockState(box);
      context.assertTrue(
          state.get(DepositBoxBlock.LOCK) == BoxLock.TWIN, name + "crew box has no twin lock");
      for (final BlockPos keyhole : TwinLayout.keyholesOf(box, state.get(DepositBoxBlock.FACING))) {
        context.assertTrue(
            context.getWorld().getBlockState(keyhole).isOf(TwinKeyholes.block())
                && site.fixtures(VaultFixture.TWIN_KEYHOLE).contains(keyhole),
            name + "crew box keyhole missing at " + keyhole);
      }
    }
  }

  private static int keptBoxSpots(final ServerWorld world, final VaultSite site) {
    final List<VaultSocket> sockets = site.sockets();
    final InteriorPlan plan =
        InteriorPlans.of(
            world.getRegistryManager(),
            world.getStructureTemplateManager(),
            sockets.stream().map(VaultSocket::pool).toList(),
            0);
    int kept = 0;
    for (int index = 0; index < sockets.size(); index++) {
      final VaultSocket socket = sockets.get(index);
      final RoomSpots spots =
          plan.sockets().get(index).variants().stream()
              .filter(variant -> variant.template().equals(socket.template().getPath()))
              .findFirst()
              .orElseThrow()
              .spots();
      kept +=
          spots.fixedBoxes()
              + (int)
                  spots.boxes().stream().filter(spot -> !socket.cleared().contains(spot)).count();
    }
    return kept;
  }

  private static void proves(final TestContext context, final Spec spec, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    final String name = spec.structure() + " ";
    context.assertTrue(site.type() == spec.type(), name + "adopted as the wrong type");
    context.assertTrue(
        site.wards().size() == spec.wards(), name + "has " + site.wards().size() + " wards");
    context.assertTrue(
        site.fixtures(VaultFixture.SEALED_DOOR).size() == spec.doors(),
        name + "has " + site.fixtures(VaultFixture.SEALED_DOOR).size() + " sealed doors");
    final int boxes = site.fixtures(VaultFixture.DEPOSIT_BOX).size();
    if (site.sockets().isEmpty()) {
      context.assertTrue(boxes == spec.boxes(), name + "has " + boxes + " boxes");
    } else {
      context.assertTrue(
          boxes >= Math.max(FEWEST_ROLLED_BOXES, spec.boxes() - ROLLED_BOX_SPREAD)
              && boxes <= spec.boxes() + ROLLED_BOX_SPREAD,
          name + "rolled " + boxes + " boxes");
      context.assertTrue(
          boxes == keptBoxSpots(world, site),
          name + "has " + boxes + " boxes, not the " + keptBoxSpots(world, site) + " it rolled");
    }
    lockersBesideEachBarracks(context, name, site);
    for (final BlockPos locker : site.fixtures(VaultFixture.LOCKER)) {
      final BlockState state = world.getBlockState(locker);
      context.assertTrue(
          state.getBlock() instanceof DepositBoxBlock
              && state.get(DepositBoxBlock.KIND) == DepositBoxKind.LOCKER,
          name + "footlocker missing at " + locker);
    }
    crewBoxesHaveTheirKeyholes(context, name, site);
    for (final BlockPos door : site.fixtures(VaultFixture.SEALED_DOOR)) {
      context.assertTrue(SealedDoors.isSealed(world.getBlockState(door)), name + "door missing");
      context.assertTrue(
          DoorLocks.store(world).get(door).filter(lock -> lock.locked()).isPresent(),
          name + "door is not locked");
    }
    context.assertTrue(
        !site.entrance().equals(site.bounds().getCenter()) && world.isAir(site.entrance()),
        name + "has no entrance marker");
    context.assertFalse(
        site.sockets().stream().anyMatch(socket -> socket.box().contains(site.entrance())),
        name + "has its entrance inside a rolled room");
    site.wards().forEach(ward -> sealedAllRound(context, name, ward));
    nothingLeftBehind(context, name, site);
    topPrizeIsFurthest(context, name, site);
    site.fixtures(VaultFixture.BELL)
        .forEach(
            bell ->
                context.assertTrue(world.getBlockState(bell).isOf(Blocks.BELL), name + "no bell"));
  }

  private static void mainDoorLeadsOutside(
      final TestContext context, final Spec spec, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    final Optional<VaultThreshold> door = Doorstep.threshold(world, site);
    final List<BlockPos> ground =
        door.map(found -> VaultStructureRig.layGroundOutside(world, found)).orElse(List.of());
    final Optional<BlockPos> doorstep = Doorstep.walkedTo(world, site);
    ground.forEach(pos -> world.setBlockState(pos, Blocks.AIR.getDefaultState(), QUIETLY));
    final BlockPos from = door.map(VaultThreshold::floor).orElse(site.entrance());
    context.assertTrue(
        doorstep
            .filter(pos -> !site.warded(pos) && pos.isWithinDistance(from, DOORSTEP_REACH))
            .isPresent(),
        spec.structure() + " walks out from its main door at " + from + " to " + doorstep);
    context.assertTrue(
        world.getTopY(
                Heightmap.Type.MOTION_BLOCKING,
                doorstep.orElseThrow().getX(),
                doorstep.orElseThrow().getZ())
            <= doorstep.orElseThrow().getY(),
        spec.structure() + " doorstep " + doorstep + " is under a roof");
  }

  private static void provesItsOwnFittings(
      final TestContext context, final Spec spec, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    if (spec.type() == VaultTypes.BLACK_TREASURY) {
      context.assertTrue(site.fixtures(VaultFixture.CHAIN).size() == CHAINS, "Chains were missed");
      context.assertTrue(TreasuryChains.standing(world, site) == CHAINS, "A chain has no links");
    }
    if (spec.type() == VaultTypes.CUSTOMS_HOUSE) {
      context.assertTrue(
          site.fixtures(VaultFixture.DROWNED_POST).size() == 3, "Drowned posts were missed");
    }
    if (spec.type() == VaultTypes.DEEP_RESERVE) {
      context.assertTrue(site.fixtures(VaultFixture.CATALYST).size() == 2, "Catalysts were missed");
      final BlockBox box = site.bounds();
      int sculkDoorCells = 0;
      for (final BlockPos pos :
          BlockPos.iterate(
              box.getMinX(),
              box.getMinY(),
              box.getMinZ(),
              box.getMaxX(),
              box.getMaxY(),
              box.getMaxZ())) {
        if (Registries.BLOCK
            .getId(world.getBlockState(pos).getBlock())
            .getPath()
            .equals("sculk_door")) {
          context.assertTrue(
              DoorStructures.at(world, pos).isPresent(), "A side door has no structure");
          sculkDoorCells++;
        }
      }
      context.assertTrue(sculkDoorCells == 4, "Two side doors, found cells: " + sculkDoorCells);
    }
  }

  private static void sealedAllRound(
      final TestContext context, final String name, final BlockBox ward) {
    final ServerWorld world = context.getWorld();
    for (final BlockPos pos :
        BlockPos.iterate(
            ward.getMinX(),
            ward.getMinY(),
            ward.getMinZ(),
            ward.getMaxX(),
            ward.getMaxY(),
            ward.getMaxZ())) {
      final boolean edge =
          pos.getX() == ward.getMinX()
              || pos.getX() == ward.getMaxX()
              || pos.getY() == ward.getMinY()
              || pos.getY() == ward.getMaxY()
              || pos.getZ() == ward.getMinZ()
              || pos.getZ() == ward.getMaxZ();
      if (edge) {
        final BlockState state = world.getBlockState(pos);
        context.assertTrue(
            state.getBlock() instanceof ShellBlock || SealedDoors.isSealed(state),
            name + "gap in the shell at " + pos + ": " + state);
      } else {
        context.assertTrue(
            !world.getBlockState(pos).isBurnable(), name + "ward can burn at " + pos);
      }
    }
  }

  private static void nothingLeftBehind(
      final TestContext context, final String name, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    final BlockBox box = site.bounds();
    for (final BlockPos pos :
        BlockPos.iterate(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMaxY(),
            box.getMaxZ())) {
      final BlockState state = world.getBlockState(pos);
      context.assertTrue(
          !(state.getBlock() instanceof VaultMarkerBlock)
              && !(state.getBlock() instanceof SealedDoorSeedBlock)
              && !state.isOf(Blocks.JIGSAW),
          name + "left " + state + " at " + pos);
    }
  }

  private static void topPrizeIsFurthest(
      final TestContext context, final String name, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    for (final BlockPos box : site.fixtures(VaultFixture.DEPOSIT_BOX)) {
      final BlockState state = world.getBlockState(box);
      context.assertTrue(state.getBlock() instanceof DepositBoxBlock, name + "box gone at " + box);
      if (state.get(DepositBoxBlock.KIND) == DepositBoxKind.TOP) {
        final BlockPos door =
            site.fixtures(VaultFixture.SEALED_DOOR).stream()
                .min(Comparator.comparingInt(pos -> Math.abs(pos.getY() - box.getY())))
                .orElseThrow();
        final double distance = box.getSquaredDistance(door);
        final List<BlockBox> wards =
            site.wards().stream().filter(ward -> ward.contains(box)).toList();
        for (final BlockPos other : site.fixtures(VaultFixture.DEPOSIT_BOX)) {
          if (Math.abs(other.getY() - box.getY()) <= 2
              && wards.stream().anyMatch(ward -> ward.contains(other))) {
            context.assertTrue(
                other.getSquaredDistance(door) <= distance, name + "top prize is not furthest");
          }
        }
      }
    }
  }

  private static void mine(
      final TestContext context,
      final ServerPlayerEntity player,
      final BlockPos target,
      final PlayerActionC2SPacket.Action action) {
    player.interactionManager.processBlockBreakingAction(
        target, action, Direction.UP, context.getWorld().getTopY(), 0);
  }

  private static void shortcutsFail(final TestContext context, final VaultSite site) {
    final ServerWorld world = context.getWorld();
    final BlockBox ward = site.wards().getFirst();
    final BlockPos door = site.fixtures(VaultFixture.SEALED_DOOR).getFirst();
    final BlockPos shell =
        new BlockPos(ward.getCenter().getX(), ward.getMaxY(), ward.getCenter().getZ());
    final BlockState wall = world.getBlockState(shell);
    context.assertTrue(wall.getBlock() instanceof ShellBlock, "The roof should be shell: " + wall);

    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, BlockPos.ORIGIN.up())
            .player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
    for (final BlockPos target : List.of(shell, door)) {
      player.refreshPositionAndAngles(target.up(2), 0.0f, 0.0f);
      mine(context, player, target, PlayerActionC2SPacket.Action.START_DESTROY_BLOCK);
      mine(context, player, target, PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK);
    }
    context.assertTrue(world.getBlockState(shell).equals(wall), "A pickaxe broke shell");
    context.assertTrue(SealedDoors.isSealed(world.getBlockState(door)), "A pickaxe broke the door");
    world.createExplosion(
        null,
        shell.getX() + 0.5,
        shell.getY() + 1.5,
        shell.getZ() + 0.5,
        BLAST,
        World.ExplosionSourceType.TNT);
    context.assertTrue(world.getBlockState(shell).equals(wall), "An explosion broke shell");
    context.assertTrue(SealedDoors.isSealed(world.getBlockState(door)), "An explosion broke it");
    context.assertTrue(
        wall.getPistonBehavior() == PistonBehavior.BLOCK
            && world.getBlockState(door).getPistonBehavior() == PistonBehavior.BLOCK,
        "A piston could move the seal");
    context.assertTrue(
        wall.isIn(BlockTags.WITHER_IMMUNE)
            && wall.isIn(BlockTags.DRAGON_IMMUNE)
            && !wall.isIn(BlockTags.ENDERMAN_HOLDABLE)
            && !wall.isBurnable(),
        "A mob or fire could take shell");
    final BlockPos above = site.bounds().getCenter().withY(site.bounds().getMaxY() + 2);
    player.refreshPositionAndAngles(above, 0.0f, 0.0f);
    final BlockPos inside = ward.getCenter();
    final Vec3d target = Vec3d.ofCenter(inside);
    context.assertTrue(
        VaultWards.bars(player, target.x, target.y, target.z), "Chorus fruit landed in a ward");
    context.assertTrue(
        VaultWards.holdsFluid(world, inside, shell.up(), false), "Water left the ward");
    for (final BlockPos box : site.fixtures(VaultFixture.DEPOSIT_BOX)) {
      context.assertTrue(
          HopperBlockEntity.getInventoryAt(world, box) == null, "A hopper reached a box");
    }
    player.interactionManager.interactBlock(
        player,
        world,
        new ItemStack(Items.STICK),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(door), Direction.NORTH, door, false));
    context.assertTrue(
        DoorLocks.store(world).get(door).filter(lock -> lock.locked()).isPresent(),
        "Use opened a sealed door");
    ConnectedTestPlayer.leaveWithoutFinishing(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aWaystationGeneratesWhole(TestContext context) {
    provesAll(context, WAYSTATIONS);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCustomsHouseGeneratesWhole(TestContext context) {
    provesAll(context, CUSTOMS);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMintGeneratesWhole(TestContext context) {
    provesAll(context, MINT);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBankGeneratesWhole(TestContext context) {
    provesAll(context, BANK);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeepReserveGeneratesWhole(TestContext context) {
    provesAll(context, RESERVE);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlackTreasuryGeneratesWhole(TestContext context) {
    provesAll(context, TREASURY);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void adoptionFindsThePostsInChunksNobodyLoaded(TestContext context) {
    final ChunkPos chunk = new ChunkPos(FAR + ROTATIONS * GAP, FAR);
    final VaultStructureRig rig =
        VaultStructureRig.build(
            context.getWorld(), "bank_plains", "vault/bank/plains/hall", chunk, 150, 1L);
    rig.adoptOneChunk();
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          try {
            final VaultSite site = rig.site();
            context.assertTrue(
                site.fixtures(VaultFixture.CLERK_POST).size() == 4, "Clerk posts were missed");
            context.assertTrue(
                site.fixtures(VaultFixture.SEALED_DOOR).size() == 3, "Doors were missed");
          } finally {
            rig.remove();
          }
          context.complete();
        });
  }

  private static void force(final ServerWorld world, final long chunk, final boolean forced) {
    final ChunkPos pos = new ChunkPos(chunk);
    world.setChunkForced(pos.x, pos.z, forced);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPostFoundAfterTheGarrisonStillGetsItsGuard(TestContext context) {
    final ChunkPos chunk = new ChunkPos(FAR + (ROTATIONS + 1) * GAP, FAR);
    final VaultStructureRig rig =
        VaultStructureRig.build(
            context.getWorld(), "bank_plains", "vault/bank/plains/hall", chunk, 150, 1L);
    final ServerWorld world = context.getWorld();
    rig.adoptOneChunk();
    final List<Long> chunks = SiteChunks.of(rig.site().bounds());
    chunks.forEach(pos -> force(world, pos, true));
    final long key = rig.site().key();
    final int known = rig.site().fixtures(VaultFixture.CLERK_POST).size();
    VaultSites.of(world).updateRun(key, run -> run.withGarrisoned(true));
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          try {
            final VaultSite site = rig.site();
            final int found = site.fixtures(VaultFixture.CLERK_POST).size();
            final int guards =
                (int)
                    VaultGarrison.enemies(context.getWorld(), site).stream()
                        .filter(ClerkEntity.class::isInstance)
                        .count();
            context.assertTrue(found > known, "The test needs a post found late, got " + found);
            context.assertTrue(guards == found - known, "One clerk per late post, got " + guards);
          } finally {
            chunks.forEach(pos -> force(world, pos, false));
            rig.remove();
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theTreasuryLaysItsBasinBeforeItsBuildings(final TestContext context) {
    final VaultStructure treasury =
        (VaultStructure) VaultStructureRig.structure(context.getWorld(), "black_treasury");
    final List<StructurePiece> built =
        VaultStructureRig.layout(
                context.getWorld(),
                "vault/black_treasury/gatehouse",
                new ChunkPos(0, 0),
                0L,
                treasury.reach())
            .pieces();
    final List<StructurePiece> pieces = treasury.withBasin(built, 0L, new ChunkPos(0, 0));
    context.assertTrue(pieces.getFirst() instanceof VaultBasin, "The basin must come first");
    context.assertTrue(
        pieces.subList(1, pieces.size()).equals(built), "Every built piece follows the basin");
    context.complete();
  }
}
