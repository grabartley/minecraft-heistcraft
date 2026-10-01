package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.block.AutomaticDoorBlock;
import com.grahambartley.moredoors.block.CurtainDoorBlock;
import com.grahambartley.moredoors.block.DyedDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModBlockEntities {

  public static final Identifier SLIDING_DOOR_ID = Identifier.of(MoreDoors.MOD_ID, "sliding_door");

  public static final Identifier DYED_DOOR_ID = Identifier.of(MoreDoors.MOD_ID, "dyed_door");

  public static final Identifier DYED_SLIDING_DOOR_ID =
      Identifier.of(MoreDoors.MOD_ID, "dyed_sliding_door");

  public static final Identifier AUTOMATIC_DOOR_ID =
      Identifier.of(MoreDoors.MOD_ID, "automatic_door");

  public static final Identifier VAULT_DOOR_ID = Identifier.of(MoreDoors.MOD_ID, "vault_door");

  private static BlockEntityType<SlidingDoorBlockEntity> slidingDoor;
  private static BlockEntityType<DyedDoorBlockEntity> dyedDoor;
  private static BlockEntityType<DyedSlidingDoorBlockEntity> dyedSlidingDoor;
  private static BlockEntityType<AutomaticDoorBlockEntity> automaticDoor;
  private static BlockEntityType<VaultDoorBlockEntity> vaultDoor;

  private ModBlockEntities() {}

  public static void register(final List<RegisteredDoor> doors) {
    slidingDoor =
        register(
            SLIDING_DOOR_ID,
            SlidingDoorBlockEntity::new,
            blocks(
                doors,
                block ->
                    block instanceof SlidingDoorBlock
                        && !(block instanceof CurtainDoorBlock)
                        && !(block instanceof AutomaticDoorBlock)));
    dyedDoor =
        register(
            DYED_DOOR_ID,
            DyedDoorBlockEntity::new,
            blocks(
                doors,
                block -> block instanceof DyedDoorBlock || block instanceof CurtainDoorBlock));
    dyedSlidingDoor =
        register(
            DYED_SLIDING_DOOR_ID,
            DyedSlidingDoorBlockEntity::new,
            blocks(doors, CurtainDoorBlock.class::isInstance));
    automaticDoor =
        register(
            AUTOMATIC_DOOR_ID,
            AutomaticDoorBlockEntity::new,
            blocks(doors, AutomaticDoorBlock.class::isInstance));
    vaultDoor =
        register(
            VAULT_DOOR_ID,
            VaultDoorBlockEntity::new,
            blocks(doors, VaultDoorBlock.class::isInstance));
  }

  private static Block[] blocks(final List<RegisteredDoor> doors, final Predicate<Block> kept) {
    return doors.stream().map(RegisteredDoor::block).filter(kept).toArray(Block[]::new);
  }

  private static <T extends BlockEntity> BlockEntityType<T> register(
      final Identifier id,
      final BlockEntityType.BlockEntityFactory<T> factory,
      final Block[] blocks) {
    return Registry.register(
        Registries.BLOCK_ENTITY_TYPE,
        id,
        BlockEntityType.Builder.create(factory, blocks).build(null));
  }

  public static BlockEntityType<DyedDoorBlockEntity> dyedDoor() {
    return registered(dyedDoor);
  }

  public static BlockEntityType<SlidingDoorBlockEntity> slidingDoor() {
    return registered(slidingDoor);
  }

  public static BlockEntityType<DyedSlidingDoorBlockEntity> dyedSlidingDoor() {
    return registered(dyedSlidingDoor);
  }

  public static BlockEntityType<AutomaticDoorBlockEntity> automaticDoor() {
    return registered(automaticDoor);
  }

  public static BlockEntityType<VaultDoorBlockEntity> vaultDoor() {
    return registered(vaultDoor);
  }

  private static <T extends BlockEntity> BlockEntityType<T> registered(
      final BlockEntityType<T> type) {
    if (type == null) {
      throw new IllegalStateException("Block entity types are not registered yet");
    }
    return type;
  }
}
