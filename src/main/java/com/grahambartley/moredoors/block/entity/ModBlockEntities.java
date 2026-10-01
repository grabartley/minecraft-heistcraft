package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.block.DyedDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModBlockEntities {

  public static final Identifier SLIDING_DOOR_ID = Identifier.of(MoreDoors.MOD_ID, "sliding_door");

  public static final Identifier DYED_DOOR_ID = Identifier.of(MoreDoors.MOD_ID, "dyed_door");

  private static BlockEntityType<SlidingDoorBlockEntity> slidingDoor;
  private static BlockEntityType<DyedDoorBlockEntity> dyedDoor;

  private ModBlockEntities() {}

  public static void register(final List<RegisteredDoor> doors) {
    final Block[] sliding =
        doors.stream()
            .map(RegisteredDoor::block)
            .filter(SlidingDoorBlock.class::isInstance)
            .toArray(Block[]::new);
    slidingDoor =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            SLIDING_DOOR_ID,
            BlockEntityType.Builder.create(SlidingDoorBlockEntity::new, sliding).build(null));
    final Block[] dyed =
        doors.stream()
            .map(RegisteredDoor::block)
            .filter(DyedDoorBlock.class::isInstance)
            .toArray(Block[]::new);
    dyedDoor =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            DYED_DOOR_ID,
            BlockEntityType.Builder.create(DyedDoorBlockEntity::new, dyed).build(null));
  }

  public static BlockEntityType<DyedDoorBlockEntity> dyedDoor() {
    if (dyedDoor == null) {
      throw new IllegalStateException("Block entity types are not registered yet");
    }
    return dyedDoor;
  }

  public static BlockEntityType<SlidingDoorBlockEntity> slidingDoor() {
    if (slidingDoor == null) {
      throw new IllegalStateException("Block entity types are not registered yet");
    }
    return slidingDoor;
  }
}
