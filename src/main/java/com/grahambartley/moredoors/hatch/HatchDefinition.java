package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.lock.BuiltInLockSlot;
import com.grahambartley.moredoors.registry.DoorTransparency;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.util.Identifier;

public record HatchDefinition(
    String name,
    BlockSetType blockSetType,
    Supplier<AbstractBlock.Settings> blockSettings,
    int swingTicks,
    DoorTransparency transparency,
    Optional<BuiltInLockSlot> builtInLock,
    boolean heavy) {

  public static final int STANDARD_SWING_TICKS = 10;

  private static final Pattern NAME_PATTERN = Pattern.compile("[a-z0-9_]+_hatch");

  public HatchDefinition {
    if (name == null || !NAME_PATTERN.matcher(name).matches()) {
      throw new IllegalArgumentException("A hatch name must end with _hatch: " + name);
    }
    if (swingTicks < 1) {
      throw new IllegalArgumentException("Hatch " + name + " has to take some time to move");
    }
  }

  public static HatchDefinition of(
      final String name,
      final BlockSetType blockSetType,
      final Supplier<AbstractBlock.Settings> blockSettings) {
    return new HatchDefinition(
        name,
        blockSetType,
        blockSettings,
        STANDARD_SWING_TICKS,
        DoorTransparency.CUTOUT,
        Optional.empty(),
        false);
  }

  public HatchDefinition with(final DoorTransparency newTransparency) {
    return new HatchDefinition(
        name, blockSetType, blockSettings, swingTicks, newTransparency, builtInLock, heavy);
  }

  public HatchDefinition heavyWith(final BuiltInLockSlot slot) {
    return new HatchDefinition(
        name,
        blockSetType,
        blockSettings,
        AnimatedLeafDoor.SWING_TICKS,
        transparency,
        Optional.of(slot),
        true);
  }

  public Identifier id() {
    return Identifier.of(MoreDoors.MOD_ID, name);
  }
}
