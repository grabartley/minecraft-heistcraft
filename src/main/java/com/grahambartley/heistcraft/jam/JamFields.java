package com.grahambartley.heistcraft.jam;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class JamFields extends PersistentState {

  private static final String SAVE_ID = HeistCraft.MOD_ID + "_jams";
  private static final String KEY_FIELDS = "fields";
  private static final Codec<List<JamField>> CODEC = JamField.CODEC.listOf();
  private static final Type<JamFields> TYPE = new Type<>(JamFields::new, JamFields::fromNbt, null);

  private final List<JamField> fields = new CopyOnWriteArrayList<>();

  static JamFields of(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
  }

  static JamFields fromNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup lookup) {
    final JamFields read = new JamFields();
    CODEC
        .parse(NbtOps.INSTANCE, nbt.get(KEY_FIELDS))
        .resultOrPartial(HeistCraft.LOGGER::warn)
        .ifPresent(read.fields::addAll);
    return read;
  }

  @Override
  public NbtCompound writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup lookup) {
    nbt.put(KEY_FIELDS, CODEC.encodeStart(NbtOps.INSTANCE, List.copyOf(fields)).getOrThrow());
    return nbt;
  }

  public boolean isEmpty() {
    return fields.isEmpty();
  }

  public List<JamField> all() {
    return List.copyOf(fields);
  }

  public void add(final JamField field) {
    fields.add(field);
    markDirty();
  }

  public void remove(final JamField field) {
    fields.remove(field);
    markDirty();
  }

  public long left(final BlockPos pos, final long now) {
    long left = 0L;
    for (final JamField field : fields) {
      if (field.active(now) && field.covers(pos)) {
        left = Math.max(left, field.until() - now);
      }
    }
    return left;
  }
}
