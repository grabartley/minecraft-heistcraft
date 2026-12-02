package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorAttachmentStoreTest {

  private static final DoorAttachmentType<String> LOCKS =
      new DoorAttachmentType<>("locks", Codec.STRING);
  private static final BlockPos POS = new BlockPos(12, 70, -34);

  private final DoorAttachmentStore<String> store = new DoorAttachmentStore<>(LOCKS);

  private DoorAttachmentStore<String> roundTrip(final DoorAttachmentStore<String> original) {
    final NbtCompound nbt = original.writeNbt(new NbtCompound(), NbtOps.INSTANCE);
    return DoorAttachmentStore.fromNbt(LOCKS, nbt, NbtOps.INSTANCE);
  }

  @Test
  @DisplayName(
      "saved attachments declare no vanilla datafix type so Minecraft datafixers never rewrite them")
  void persistentStateTypeHasNoDataFixType() {
    assertNull(DoorAttachmentStore.persistentStateType(LOCKS).type());
  }

  @Test
  @DisplayName("an attachment is found again at the position it was attached to")
  void attachThenGet() {
    store.attach(POS, "iron lock");

    assertEquals(Optional.of("iron lock"), store.get(POS));
    assertTrue(store.has(POS));
  }

  @Test
  @DisplayName("attaching marks the store for saving so the change reaches disk")
  void attachMarksDirty() {
    assertFalse(store.isDirty());

    store.attach(POS, "iron lock");

    assertTrue(store.isDirty());
  }

  @Test
  @DisplayName("detaching an existing attachment marks the store for saving")
  void detachMarksDirty() {
    store.attach(POS, "iron lock");
    store.setDirty(false);

    assertEquals(Optional.of("iron lock"), store.detach(POS));
    assertTrue(store.isDirty());
  }

  @Test
  @DisplayName("detaching nothing leaves the store clean, so an idle world writes no save file")
  void detachMissingLeavesClean() {
    store.setDirty(false);

    assertEquals(Optional.empty(), store.detach(POS));
    assertFalse(store.isDirty());
  }

  @Test
  @DisplayName("attachments survive being written out and read back, as they must across a restart")
  void survivesRoundTrip() {
    store.attach(POS, "iron lock");
    store.attach(POS.up(), "gold lock");
    store.attach(new BlockPos(-30000000, -64, 30000000), "far away lock");

    final DoorAttachmentStore<String> reloaded = roundTrip(store);

    assertEquals(3, reloaded.size());
    assertEquals(Optional.of("iron lock"), reloaded.get(POS));
    assertEquals(Optional.of("gold lock"), reloaded.get(POS.up()));
    assertEquals(
        Optional.of("far away lock"), reloaded.get(new BlockPos(-30000000, -64, 30000000)));
  }

  @Test
  @DisplayName("an empty store round trips to an empty store rather than failing to load")
  void emptyRoundTrip() {
    assertEquals(0, roundTrip(store).size());
  }

  @Test
  @DisplayName("a reloaded store is clean, so simply loading a world does not rewrite it")
  void reloadedStoreIsClean() {
    store.attach(POS, "iron lock");

    assertFalse(roundTrip(store).isDirty());
  }

  @Test
  @DisplayName("a save file with no attachment list loads as an empty store instead of crashing")
  void missingListLoadsEmpty() {
    assertEquals(0, DoorAttachmentStore.fromNbt(LOCKS, new NbtCompound(), NbtOps.INSTANCE).size());
  }

  @Test
  @DisplayName("a corrupted entry is skipped and the entries around it still load")
  void corruptedEntriesAreSkipped() {
    store.attach(POS, "iron lock");
    final NbtCompound nbt = store.writeNbt(new NbtCompound(), NbtOps.INSTANCE);
    final NbtList entries = nbt.getList("attachments", NbtElement.COMPOUND_TYPE);

    final NbtCompound noPosition = new NbtCompound();
    noPosition.put("value", NbtString.of("orphan lock"));
    entries.add(noPosition);

    final NbtCompound noValue = new NbtCompound();
    noValue.putLong("pos", POS.up().asLong());
    entries.add(noValue);

    final NbtCompound wrongValueType = new NbtCompound();
    wrongValueType.putLong("pos", POS.down().asLong());
    wrongValueType.put("value", new NbtList());
    entries.add(wrongValueType);

    final DoorAttachmentStore<String> reloaded =
        DoorAttachmentStore.fromNbt(LOCKS, nbt, NbtOps.INSTANCE);

    assertEquals(1, reloaded.size());
    assertEquals(Optional.of("iron lock"), reloaded.get(POS));
  }

  @Test
  @DisplayName("two stores of the same type hold independent attachments, as two worlds must")
  void storesAreIndependent() {
    final DoorAttachmentStore<String> other = new DoorAttachmentStore<>(LOCKS);

    store.attach(POS, "iron lock");

    assertEquals(Optional.empty(), other.get(POS));
    assertEquals(Map.of(POS, "iron lock"), store.snapshot());
    assertEquals(Map.of(), other.snapshot());
  }
}
