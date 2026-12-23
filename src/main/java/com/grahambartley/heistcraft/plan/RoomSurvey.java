package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockAnchor;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class RoomSurvey {

  public static final List<VaultFixture> GUARD_POSTS =
      List.of(
          VaultFixture.TURNKEY_POST,
          VaultFixture.BELLRINGER_POST,
          VaultFixture.CLERK_POST,
          VaultFixture.BAILIFF_POST,
          VaultFixture.BOSS_POST,
          VaultFixture.DROWNED_POST);

  private RoomSurvey() {}

  public static CasedRoom of(final ServerWorld world, final VaultSite site, final int index) {
    final VaultRoom room = site.rooms().get(index);
    final BlockBox box = room.box();
    final List<RoomMark> marks = new ArrayList<>();
    final Set<BlockPos> doors = new LinkedHashSet<>();
    for (final BlockPos cell :
        BlockPos.iterate(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMaxY(),
            box.getMaxZ())) {
      final BlockState state = world.getBlockState(cell);
      if (state.isOf(Blocks.TRIPWIRE)) {
        marks.add(RoomMark.of(RoomMarkKind.TRIPWIRE, cell));
      } else if (AttachmentHolders.holds(state.getBlock())) {
        LockAnchor.of(world, cell)
            .filter(
                anchor ->
                    !(state.getBlock() instanceof TrapdoorBlock)
                        || DoorLocks.at(world, anchor).isPresent())
            .ifPresent(doors::add);
      }
    }
    for (final BlockPos door : doors) {
      marks.add(
          RoomMark.locked(RoomMarkKind.DOOR, door, DoorLocks.at(world, door).map(DoorLock::metal)));
    }
    for (final BlockPos depositBox : within(site, VaultFixture.DEPOSIT_BOX, room)) {
      marks.add(RoomMark.locked(RoomMarkKind.BOX, depositBox, boxMetal(world, depositBox)));
    }
    within(site, VaultFixture.CREW_BOX, room)
        .forEach(pos -> marks.add(RoomMark.locked(RoomMarkKind.BOX, pos, boxMetal(world, pos))));
    for (final VaultFixture post : GUARD_POSTS) {
      within(site, post, room).forEach(pos -> marks.add(RoomMark.of(RoomMarkKind.GUARD_POST, pos)));
    }
    within(site, VaultFixture.BELL_PULL, room)
        .forEach(pos -> marks.add(RoomMark.of(RoomMarkKind.BELL_PULL, pos)));
    return new CasedRoom(index, room.name(), box, marks);
  }

  private static List<BlockPos> within(
      final VaultSite site, final VaultFixture fixture, final VaultRoom room) {
    return site.fixtures(fixture).stream()
        .filter(room.box()::contains)
        .sorted(BlockPos::compareTo)
        .toList();
  }

  private static Optional<LockMetal> boxMetal(final ServerWorld world, final BlockPos pos) {
    return world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box
        ? box.asLock().map(DoorLock::metal)
        : Optional.empty();
  }
}
