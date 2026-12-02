package com.grahambartley.heistcraft.block.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.dye.DoorDye;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DyeSlotTest {

  @Test
  @DisplayName("a new slot holds no colour")
  void aNewSlotIsUndyed() {
    assertEquals(DoorDye.UNDYED, new DyeSlot().dye());
  }

  @Test
  @DisplayName("setting a colour says whether it changed anything")
  void settingReportsAChange() {
    final DyeSlot slot = new DyeSlot();

    assertTrue(slot.set(DoorDye.RED));
    assertFalse(slot.set(DoorDye.RED));
    assertEquals(DoorDye.RED, slot.dye());
  }

  @ParameterizedTest
  @EnumSource(DoorDye.class)
  @DisplayName("every colour survives being saved and loaded")
  void everyColourRoundTrips(final DoorDye dye) {
    final DyeSlot saved = new DyeSlot();
    saved.set(dye);
    final NbtCompound nbt = new NbtCompound();
    saved.write(nbt);
    final DyeSlot loaded = new DyeSlot();
    loaded.read(nbt);

    assertEquals(dye, loaded.dye());
  }

  @Test
  @DisplayName("a cell saved with no colour at all loads as undyed")
  void nothingSavedLoadsAsUndyed() {
    final DyeSlot slot = new DyeSlot();
    slot.set(DoorDye.BLUE);
    slot.read(new NbtCompound());

    assertEquals(DoorDye.UNDYED, slot.dye());
  }
}
