package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.structure.DoorStructureDismantler;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.thrown.RecoverablePropEntity;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DroppedItemOwners;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.roll.RoomPick;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.shared.chunks.ChunkEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class InteriorRebuild {

  private static final int CLEARING = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS;

  private InteriorRebuild() {}

  public static boolean enabled() {
    return ServerConfigHolder.current().heists().interiorRerollEnabled();
  }

  public static long seed(final ServerWorld world, final VaultSite site) {
    return InteriorRoll.seed(world.getSeed(), site.key(), site.runs());
  }

  public static boolean rerolls(final VaultSite site) {
    return enabled() && !site.sockets().isEmpty();
  }

  public static VaultSite reroll(final ServerWorld world, final VaultSite site) {
    if (site.sockets().isEmpty()) {
      return site;
    }
    final List<VaultSocket> sockets = rolledSockets(world, site);
    return VaultSites.of(world)
        .update(
            site.key(),
            current -> {
              VaultSite rolled =
                  current.withInterior(
                      wards(current, sockets),
                      rooms(current, sockets),
                      sockets,
                      StaffRooms.rerolled(world.getStructureTemplateManager(), current, sockets));
              for (final VaultSocket socket : sockets) {
                rolled = rolled.withoutFixturesIn(socket.box());
              }
              return rolled;
            });
  }

  public static InteriorPlan plan(final ServerWorld world, final VaultSite site) {
    return InteriorPlans.of(
        world.getRegistryManager(),
        world.getStructureTemplateManager(),
        site.sockets().stream().map(VaultSocket::pool).toList(),
        VaultTypes.of(world, site.type()).depositBoxes());
  }

  public static List<VaultSocket> rolledSockets(final ServerWorld world, final VaultSite site) {
    final InteriorPlan plan = plan(world, site);
    final List<RoomPick> picks = InteriorRoll.roll(plan, seed(world, site));
    final List<VaultSocket> rolled = new ArrayList<>();
    for (int index = 0; index < picks.size(); index++) {
      final RoomPick pick = picks.get(index);
      final VaultSocket socket = site.sockets().get(index);
      rolled.add(
          socket.rolled(
              Identifier.of(
                  socket.pool().getNamespace(),
                  plan.sockets().get(index).variants().get(pick.variant()).template()),
              pick.cleared()));
    }
    return rolled;
  }

  public static boolean playerNearby(final ServerWorld world, final VaultSite site) {
    return world.getPlayers().stream().map(PlayerEntity::getBlockPos).anyMatch(site::nearby);
  }

  public static void rebuildIn(
      final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    for (final VaultSocket socket : site.sockets()) {
      final Optional<BlockBox> clip = clipped(socket.box(), chunk);
      if (clip.isPresent()) {
        if (ChunkEntities.shown(world, chunk)) {
          rescueDroppedItems(world, site, clip.get());
        } else {
          PendingRoomRescues.of(world).expect(chunk, site.key());
        }
        clear(world, site, clip.get());
        InteriorWorldgen.rolledElement(
                socket.pool(), socket.template(), socket.cleared(), world.getRegistryManager())
            .generate(
                world.getStructureTemplateManager(),
                world,
                world.getStructureAccessor(),
                world.getChunkManager().getChunkGenerator(),
                socket.pos(),
                socket.pivot(),
                socket.rotation(),
                clip.get(),
                Random.create(seed(world, site) ^ chunk.toLong()),
                socket.liquids(),
                false);
        VaultFixtureScan.scan(
            world,
            world.getChunk(chunk.x, chunk.z),
            VaultSites.of(world),
            VaultSites.of(world).latest(site),
            clip.get());
      }
    }
  }

  public static Optional<BlockBox> clipped(final BlockBox box, final ChunkPos chunk) {
    final int minX = Math.max(box.getMinX(), chunk.getStartX());
    final int maxX = Math.min(box.getMaxX(), chunk.getEndX());
    final int minZ = Math.max(box.getMinZ(), chunk.getStartZ());
    final int maxZ = Math.min(box.getMaxZ(), chunk.getEndZ());
    return minX > maxX || minZ > maxZ
        ? Optional.empty()
        : Optional.of(new BlockBox(minX, box.getMinY(), minZ, maxX, box.getMaxY(), maxZ));
  }

  static List<BlockBox> wards(final VaultSite site, final List<VaultSocket> sockets) {
    final List<BlockBox> wards = new ArrayList<>();
    for (final BlockBox ward : site.wards()) {
      if (sockets.stream().noneMatch(socket -> encloses(socket.box(), ward))) {
        wards.add(ward);
      }
    }
    for (final VaultSocket socket : sockets) {
      if (socket.holdsVaultRoom()) {
        wards.add(VaultAdoption.insideJacket(socket.box()));
      }
    }
    return wards;
  }

  static boolean encloses(final BlockBox outer, final BlockBox inner) {
    return outer.contains(inner.getMinX(), inner.getMinY(), inner.getMinZ())
        && outer.contains(inner.getMaxX(), inner.getMaxY(), inner.getMaxZ());
  }

  static List<VaultRoom> rooms(final VaultSite site, final List<VaultSocket> sockets) {
    final List<VaultRoom> rooms = new ArrayList<>();
    for (final VaultRoom room : site.rooms()) {
      if (sockets.stream().noneMatch(socket -> socket.box().equals(room.box()))) {
        rooms.add(room);
      }
    }
    for (final VaultSocket socket : sockets) {
      RoomNames.of(socket.template().getPath())
          .ifPresent(name -> rooms.add(new VaultRoom(name, socket.box())));
    }
    return rooms;
  }

  private static void rescueDroppedItems(
      final ServerWorld world, final VaultSite site, final BlockBox clip) {
    for (final ItemEntity item :
        world.getEntitiesByClass(ItemEntity.class, Box.from(clip), ItemEntity::isAlive)) {
      rescue(world, site, item);
    }
    for (final RecoverablePropEntity prop :
        world.getEntitiesByClass(
            RecoverablePropEntity.class, Box.from(clip), RecoverablePropEntity::isAlive)) {
      rescue(world, site, prop);
    }
  }

  public static void rescue(
      final ServerWorld world, final VaultSite site, final RecoverablePropEntity prop) {
    final Optional<UUID> owner = DroppedItemOwners.of(world, prop);
    prop.takeBack()
        .ifPresent(
            stack ->
                owner.ifPresentOrElse(
                    id -> RescueBoxes.deposit(world, site, id, stack),
                    () -> RescueBoxes.leaveAtEntrance(world, site, stack)));
  }

  public static void rescue(final ServerWorld world, final VaultSite site, final ItemEntity item) {
    final Optional<UUID> owner = DroppedItemOwners.of(world, item);
    if (owner.isPresent()) {
      RescueBoxes.deposit(world, site, owner.get(), item.getStack().copy());
      item.discard();
    } else {
      final Vec3d entrance = Vec3d.ofCenter(site.entrance());
      item.refreshPositionAndAngles(
          entrance.x, entrance.y, entrance.z, item.getYaw(), item.getPitch());
      item.setNeverDespawn();
    }
  }

  private static void clear(final ServerWorld world, final VaultSite site, final BlockBox clip) {
    for (final BlockPos pos :
        BlockPos.iterate(
            clip.getMinX(),
            clip.getMinY(),
            clip.getMinZ(),
            clip.getMaxX(),
            clip.getMaxY(),
            clip.getMaxZ())) {
      DoorStructures.at(world, pos)
          .ifPresent(
              door -> {
                DoorStructureDismantler.shared().dismantle(world, door, false);
                DoorLocks.store(world).detach(door.origin());
              });
      if (world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box) {
        RescueBoxes.depositLeftovers(world, site, box);
        world.removeBlockEntity(pos);
      } else if (world.getBlockEntity(pos) instanceof Inventory inventory
          && !(inventory instanceof LootableContainerBlockEntity lootable
              && lootable.getLootTable() != null)) {
        for (int slot = 0; slot < inventory.size(); slot++) {
          final ItemStack stack = inventory.removeStack(slot);
          if (!stack.isEmpty()) {
            RescueBoxes.leaveAtEntrance(world, site, stack);
          }
        }
      }
      world.setBlockState(pos, Blocks.AIR.getDefaultState(), CLEARING);
    }
  }
}
