package com.grahambartley.moredoors.attachment;

import com.grahambartley.moredoors.MoreDoors;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Optional;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class DoorAttachmentStore<A> extends PersistentState {

  private static final String ATTACHMENTS_KEY = "attachments";
  private static final String POS_KEY = "pos";
  private static final String VALUE_KEY = "value";

  private final DoorAttachmentType<A> type;
  private final PositionKeyedAttachments<A> attachments = new PositionKeyedAttachments<>();

  public DoorAttachmentStore(final DoorAttachmentType<A> type) {
    this.type = type;
  }

  public static <A> PersistentState.Type<DoorAttachmentStore<A>> persistentStateType(
      final DoorAttachmentType<A> type) {
    return new PersistentState.Type<>(
        () -> new DoorAttachmentStore<>(type),
        (nbt, lookup) -> fromNbt(type, nbt, lookup),
        DataFixTypes.LEVEL);
  }

  public DoorAttachmentType<A> type() {
    return type;
  }

  public Optional<A> attach(final BlockPos pos, final A attachment) {
    final Optional<A> replaced = attachments.attach(pos, attachment);
    markDirty();
    return replaced;
  }

  public Optional<A> get(final BlockPos pos) {
    return attachments.get(pos);
  }

  public boolean has(final BlockPos pos) {
    return attachments.has(pos);
  }

  public Optional<A> detach(final BlockPos pos) {
    final Optional<A> removed = attachments.detach(pos);
    if (removed.isPresent()) {
      markDirty();
    }
    return removed;
  }

  public int size() {
    return attachments.size();
  }

  public Map<BlockPos, A> snapshot() {
    return attachments.snapshot();
  }

  @Override
  public NbtCompound writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup lookup) {
    return writeNbt(nbt, lookup.getOps(NbtOps.INSTANCE));
  }

  public NbtCompound writeNbt(final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    final NbtList entries = new NbtList();
    attachments
        .snapshot()
        .forEach(
            (pos, attachment) ->
                type.codec()
                    .encodeStart(ops, attachment)
                    .resultOrPartial(
                        error ->
                            MoreDoors.LOGGER.error(
                                "Dropping {} attachment at {} that failed to encode: {}",
                                type.id(),
                                pos,
                                error))
                    .ifPresent(
                        encoded -> {
                          final NbtCompound entry = new NbtCompound();
                          entry.putLong(POS_KEY, pos.asLong());
                          entry.put(VALUE_KEY, encoded);
                          entries.add(entry);
                        }));
    nbt.put(ATTACHMENTS_KEY, entries);
    return nbt;
  }

  public static <A> DoorAttachmentStore<A> fromNbt(
      final DoorAttachmentType<A> type,
      final NbtCompound nbt,
      final RegistryWrapper.WrapperLookup lookup) {
    return fromNbt(type, nbt, lookup.getOps(NbtOps.INSTANCE));
  }

  public static <A> DoorAttachmentStore<A> fromNbt(
      final DoorAttachmentType<A> type, final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    final DoorAttachmentStore<A> store = new DoorAttachmentStore<>(type);
    final NbtList entries = nbt.getList(ATTACHMENTS_KEY, NbtElement.COMPOUND_TYPE);
    for (int index = 0; index < entries.size(); index++) {
      final NbtCompound entry = entries.getCompound(index);
      if (!entry.contains(POS_KEY, NbtElement.LONG_TYPE) || !entry.contains(VALUE_KEY)) {
        MoreDoors.LOGGER.warn("Skipping malformed {} attachment entry {}", type.id(), index);
        continue;
      }
      final BlockPos pos = BlockPos.fromLong(entry.getLong(POS_KEY));
      type.codec()
          .parse(ops, entry.get(VALUE_KEY))
          .resultOrPartial(
              error ->
                  MoreDoors.LOGGER.warn(
                      "Skipping {} attachment at {} that failed to decode: {}",
                      type.id(),
                      pos,
                      error))
          .ifPresent(attachment -> store.attachments.attach(pos, attachment));
    }
    return store;
  }
}
