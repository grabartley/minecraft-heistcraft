package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.pick.PickTarget;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ViewerCountManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class DepositBoxBlockEntity extends BlockEntity implements PickTarget {

  public static final UUID SHARED_SHARE = new UUID(0L, 0L);

  private static final long LOCK_ID_HIGH_BITS = 0x6465706f73697442L;

  private static final String KEY_SHARES = "shares";
  private static final String KEY_PRIZES = "prizes";
  private static final String KEY_PRIZES_TAKEN = "prizes_taken";
  private static final String KEY_ROLL = "roll";
  private static final String KEY_OWNER = "owner";
  private static final String KEY_ITEMS = "items";
  private static final String KEY_TAKEN = "taken";
  private static final String KEY_UNLOCKED_BY = "unlocked_by";
  private static final String KEY_TEAM_ROLLED = "team_rolled";
  private static final float LID_VOLUME = 0.6f;
  private static final float LID_PITCH = 0.75f;

  private final Map<UUID, BoxShare> shares = new HashMap<>();
  private final Map<UUID, PrizeRoll> prizes = new HashMap<>();
  private final Set<UUID> prizesTaken = new HashSet<>();
  private final LinkedHashSet<UUID> takenBy = new LinkedHashSet<>();
  private final Set<UUID> unlockedBy = new HashSet<>();
  private boolean teamRolled;
  private final ViewerCountManager viewers =
      new ViewerCountManager() {
        @Override
        protected void onContainerOpen(
            final World world, final BlockPos pos, final BlockState state) {
          lid(world, pos, state, true, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN);
        }

        @Override
        protected void onContainerClose(
            final World world, final BlockPos pos, final BlockState state) {
          lid(world, pos, state, false, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE);
        }

        @Override
        protected void onViewerCountUpdate(
            final World world,
            final BlockPos pos,
            final BlockState state,
            final int oldCount,
            final int newCount) {}

        @Override
        protected boolean isPlayerViewing(final PlayerEntity player) {
          return player.currentScreenHandler instanceof DepositBoxScreenHandler handler
              && handler.box() == DepositBoxBlockEntity.this;
        }
      };

  public DepositBoxBlockEntity(final BlockPos pos, final BlockState state) {
    super(DepositBoxes.blockEntity(), pos, state);
  }

  private static void lid(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final boolean open,
      final SoundEvent sound) {
    if (world instanceof ServerWorld server) {
      SoundPlayer.shared().atBlock(server, pos, SoundCue.block(sound, LID_VOLUME, LID_PITCH));
    }
    world.setBlockState(pos, state.with(DepositBoxBlock.OPEN, open));
  }

  public UUID lockId() {
    return new UUID(LOCK_ID_HIGH_BITS, pos.asLong());
  }

  @Override
  public Optional<DoorLock> asLock() {
    return getCachedState()
        .getOrEmpty(DepositBoxBlock.LOCK)
        .flatMap(BoxLock::metal)
        .map(metal -> new DoorLock(lockId(), metal, true));
  }

  @Override
  public boolean isPickable() {
    return BoxPicking.locksApply();
  }

  @Override
  public void spring(final ServerPlayerEntity picker) {
    if (world != null) {
      world.setBlockState(pos, getCachedState().with(DepositBoxBlock.LOCK, BoxLock.NONE));
    }
    if (world instanceof ServerWorld server) {
      PrizeRolling.unlocked(server, this, picker);
    }
  }

  public Optional<BoxShare> share(final UUID owner) {
    return Optional.ofNullable(shares.get(owner));
  }

  public Optional<PrizeRoll> prize(final UUID owner) {
    return Optional.ofNullable(prizes.get(owner));
  }

  Optional<PrizeRoll> claimPrize(final UUID owner) {
    final Optional<PrizeRoll> prize = prize(owner).filter(roll -> prizesTaken.add(owner));
    if (prize.isPresent()) {
      markDirty();
    }
    return prize;
  }

  PrizeRoll holdPrize(final UUID owner, final PrizeRoll rolled) {
    prizes.put(owner, rolled);
    markDirty();
    return rolled;
  }

  boolean isUnlockedPrize() {
    return getCachedState().get(DepositBoxBlock.KIND) == DepositBoxKind.TOP
        && (asLock().isEmpty() || !isPickable());
  }

  public BoxShare hold(final UUID owner, final List<ItemStack> rolled) {
    final BoxShare share = BoxShare.of(rolled);
    shares.put(owner, share);
    markDirty();
    return share;
  }

  public void deposit(final UUID owner, final ItemStack stack) {
    shares.computeIfAbsent(owner, ignored -> BoxShare.of(List.of())).add(stack);
    markDirty();
  }

  public void unlock(final Set<UUID> hands) {
    unlockedBy.addAll(hands);
    if (world != null) {
      world.setBlockState(pos, getCachedState().with(DepositBoxBlock.LOCK, BoxLock.NONE));
    }
    markDirty();
  }

  public Set<UUID> unlockedBy() {
    return Set.copyOf(unlockedBy);
  }

  public boolean isTeamRolled() {
    return teamRolled;
  }

  void markTeamRolled() {
    teamRolled = true;
    markDirty();
  }

  public void empty() {
    shares.clear();
    prizes.clear();
    prizesTaken.clear();
    takenBy.clear();
    unlockedBy.clear();
    teamRolled = false;
    markDirty();
  }

  public Map<UUID, List<ItemStack>> leftovers() {
    final Map<UUID, List<ItemStack>> left = new HashMap<>();
    for (final Map.Entry<UUID, BoxShare> share : shares.entrySet()) {
      final List<ItemStack> stacks = share.getValue().stacks();
      if (!stacks.isEmpty()) {
        robberOwed(share.getKey())
            .ifPresent(
                robber ->
                    left.computeIfAbsent(robber, ignored -> new ArrayList<>()).addAll(stacks));
      }
    }
    return left;
  }

  private Optional<UUID> robberOwed(final UUID owner) {
    if (owner.equals(SHARED_SHARE)) {
      return takenBy.isEmpty() ? Optional.empty() : Optional.of(takenBy.getLast());
    }
    return takenBy.contains(owner) ? Optional.of(owner) : Optional.empty();
  }

  void opened(final PlayerEntity player) {
    if (!removed && !player.isSpectator() && world != null) {
      viewers.openContainer(player, world, pos, getCachedState());
    }
  }

  void closed(final PlayerEntity player) {
    if (!removed && !player.isSpectator() && world != null) {
      viewers.closeContainer(player, world, pos, getCachedState());
    }
  }

  void tickViewers() {
    if (!removed && world != null) {
      viewers.updateViewerCount(world, pos, getCachedState());
    }
  }

  private Optional<UUID> ownerOf(final BoxShare share) {
    return shares.entrySet().stream()
        .filter(held -> held.getValue() == share)
        .map(Map.Entry::getKey)
        .findFirst();
  }

  void taken(
      final PlayerEntity player,
      final BoxShare share,
      final BoxCount before,
      final BoxCount after) {
    markDirty();
    final boolean first = !takenBy.remove(player.getUuid());
    takenBy.add(player.getUuid());
    if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity taker) {
      final DepositBoxKind kind = getCachedState().get(DepositBoxBlock.KIND);
      if (first) {
        BoxTakings.taken(server, pos, kind, taker);
      }
      ownerOf(share).ifPresent(owner -> BoxTakings.prizeTaken(server, this, owner, taker));
      BoxTakings.uniquesTaken(server, pos, kind, taker, before.uniquesMissingFrom(after));
      BoxTakings.emeraldsTaken(server, pos, kind, taker, before.emeralds() - after.emeralds());
    }
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    final NbtList saved = new NbtList();
    for (final Map.Entry<UUID, BoxShare> share : shares.entrySet()) {
      final NbtCompound entry = new NbtCompound();
      entry.putUuid(KEY_OWNER, share.getKey());
      final NbtList items = new NbtList();
      share.getValue().stacks().forEach(stack -> items.add(stack.encode(registries)));
      entry.put(KEY_ITEMS, items);
      saved.add(entry);
    }
    nbt.put(KEY_SHARES, saved);
    nbt.put(KEY_PRIZES, prizesToNbt(registries));
    nbt.put(KEY_PRIZES_TAKEN, playersToNbt(prizesTaken));
    nbt.put(KEY_TAKEN, playersToNbt(takenBy));
    nbt.put(KEY_UNLOCKED_BY, playersToNbt(unlockedBy));
    nbt.putBoolean(KEY_TEAM_ROLLED, teamRolled);
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    shares.clear();
    prizesTaken.clear();
    takenBy.clear();
    unlockedBy.clear();
    for (final NbtElement saved : nbt.getList(KEY_SHARES, NbtElement.COMPOUND_TYPE)) {
      final NbtCompound entry = (NbtCompound) saved;
      final List<ItemStack> items = new ArrayList<>();
      for (final NbtElement item : entry.getList(KEY_ITEMS, NbtElement.COMPOUND_TYPE)) {
        ItemStack.fromNbt(registries, item).ifPresent(items::add);
      }
      shares.put(entry.getUuid(KEY_OWNER), BoxShare.of(items));
    }
    readPrizes(nbt, registries);
    readPlayers(nbt, KEY_PRIZES_TAKEN, prizesTaken);
    readPlayers(nbt, KEY_TAKEN, takenBy);
    readPlayers(nbt, KEY_UNLOCKED_BY, unlockedBy);
    teamRolled = nbt.getBoolean(KEY_TEAM_ROLLED);
  }

  private NbtList prizesToNbt(final RegistryWrapper.WrapperLookup registries) {
    final NbtList saved = new NbtList();
    prizes.forEach(
        (owner, roll) -> {
          final NbtCompound entry = new NbtCompound();
          entry.putUuid(KEY_OWNER, owner);
          entry.put(
              KEY_ROLL,
              PrizeRoll.CODEC.encodeStart(registries.getOps(NbtOps.INSTANCE), roll).getOrThrow());
          saved.add(entry);
        });
    return saved;
  }

  private void readPrizes(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    prizes.clear();
    for (final NbtElement saved : nbt.getList(KEY_PRIZES, NbtElement.COMPOUND_TYPE)) {
      final NbtCompound entry = (NbtCompound) saved;
      PrizeRoll.CODEC
          .parse(registries.getOps(NbtOps.INSTANCE), entry.get(KEY_ROLL))
          .resultOrPartial(HeistCraft.LOGGER::warn)
          .ifPresent(roll -> prizes.put(entry.getUuid(KEY_OWNER), roll));
    }
  }

  private static NbtList playersToNbt(final Set<UUID> players) {
    final NbtList saved = new NbtList();
    players.forEach(player -> saved.add(NbtHelper.fromUuid(player)));
    return saved;
  }

  private static void readPlayers(
      final NbtCompound nbt, final String key, final Set<UUID> players) {
    for (final NbtElement player : nbt.getList(key, NbtElement.INT_ARRAY_TYPE)) {
      players.add(NbtHelper.toUuid(player));
    }
  }
}
