package com.grahambartley.heistcraft.registry;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.lock.BuiltInLockSlot;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.util.Identifier;

public record DoorDefinition(
    String name,
    BlockSetType blockSetType,
    Supplier<AbstractBlock.Settings> blockSettings,
    DoorInteractionPipeline interactionPipeline,
    DoorTransparency transparency,
    DoorKind kind,
    Optional<BuiltInLockSlot> builtInLock) {

  private static final Pattern NAME_PATTERN = Pattern.compile("[a-z0-9_]+");
  private static final String NAME_SUFFIX = "_door";

  public DoorDefinition {
    if (name == null || !NAME_PATTERN.matcher(name).matches()) {
      throw new IllegalArgumentException(
          "Door name must be lower case letters, digits, or underscores but was: " + name);
    }
    if (!name.endsWith(NAME_SUFFIX) || name.equals(NAME_SUFFIX)) {
      throw new IllegalArgumentException("Door name must end with " + NAME_SUFFIX + ": " + name);
    }
    if (blockSetType == null) {
      throw new IllegalArgumentException("Door " + name + " needs a block set type");
    }
    if (blockSettings == null) {
      throw new IllegalArgumentException("Door " + name + " needs block settings");
    }
    if (interactionPipeline == null) {
      throw new IllegalArgumentException("Door " + name + " needs an interaction pipeline");
    }
    if (transparency == null) {
      throw new IllegalArgumentException("Door " + name + " needs a transparency");
    }
    if (kind == null) {
      throw new IllegalArgumentException("Door " + name + " needs a kind");
    }
    if (builtInLock == null) {
      throw new IllegalArgumentException("Door " + name + " needs a built-in lock or none");
    }
  }

  public static DoorDefinition of(
      final String name,
      final BlockSetType blockSetType,
      final Supplier<AbstractBlock.Settings> blockSettings) {
    return new DoorDefinition(
        name,
        blockSetType,
        blockSettings,
        DoorInteractionPipeline.STANDARD,
        DoorTransparency.CUTOUT,
        DoorKind.MULTI_BLOCK,
        Optional.empty());
  }

  public DoorDefinition with(final DoorTransparency newTransparency) {
    return new DoorDefinition(
        name, blockSetType, blockSettings, interactionPipeline, newTransparency, kind, builtInLock);
  }

  public DoorDefinition with(final DoorInteractionPipeline newPipeline) {
    return new DoorDefinition(
        name, blockSetType, blockSettings, newPipeline, transparency, kind, builtInLock);
  }

  public DoorDefinition with(final DoorKind newKind) {
    return new DoorDefinition(
        name,
        blockSetType,
        blockSettings,
        pipelineUnder(newKind),
        transparency,
        newKind,
        builtInLock);
  }

  public DoorDefinition with(final BuiltInLockSlot slot) {
    return new DoorDefinition(
        name,
        blockSetType,
        blockSettings,
        interactionPipeline,
        transparency,
        kind,
        Optional.of(slot));
  }

  private DoorInteractionPipeline pipelineUnder(final DoorKind newKind) {
    return interactionPipeline == kind.defaultPipeline()
        ? newKind.defaultPipeline()
        : interactionPipeline;
  }

  public Identifier id() {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
