package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.BuiltInLockSlot;
import com.grahambartley.heistcraft.registry.DoorTransparency;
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
    DoorTransparency transparency,
    Optional<BuiltInLockSlot> builtInLock,
    boolean heavy) {

  private static final Pattern NAME_PATTERN = Pattern.compile("[a-z0-9_]+_hatch");

  public HatchDefinition {
    if (name == null || !NAME_PATTERN.matcher(name).matches()) {
      throw new IllegalArgumentException("A hatch name must end with _hatch: " + name);
    }
  }

  public static HatchDefinition of(
      final String name,
      final BlockSetType blockSetType,
      final Supplier<AbstractBlock.Settings> blockSettings) {
    return new HatchDefinition(
        name, blockSetType, blockSettings, DoorTransparency.CUTOUT, Optional.empty(), false);
  }

  public HatchDefinition with(final DoorTransparency newTransparency) {
    return new HatchDefinition(
        name, blockSetType, blockSettings, newTransparency, builtInLock, heavy);
  }

  public HatchDefinition heavyWith(final BuiltInLockSlot slot) {
    return new HatchDefinition(
        name, blockSetType, blockSettings, transparency, Optional.of(slot), true);
  }

  public Identifier id() {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
