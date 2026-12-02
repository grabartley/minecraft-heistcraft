package com.grahambartley.heistcraft.block.entity;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.block.AnimatedLeafDoor;
import com.grahambartley.heistcraft.block.AutomaticDoorBlock;
import com.grahambartley.heistcraft.block.CurtainDoorBlock;
import com.grahambartley.heistcraft.block.DyedDoorBlock;
import com.grahambartley.heistcraft.block.PetDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.hatch.HatchBlockEntity;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModBlockEntities {

  public static final Identifier SLIDING_DOOR_ID = Identifier.of(HeistCraft.MOD_ID, "sliding_door");

  public static final Identifier DYED_DOOR_ID = Identifier.of(HeistCraft.MOD_ID, "dyed_door");

  public static final Identifier DYED_SLIDING_DOOR_ID =
      Identifier.of(HeistCraft.MOD_ID, "dyed_sliding_door");

  public static final Identifier AUTOMATIC_DOOR_ID =
      Identifier.of(HeistCraft.MOD_ID, "automatic_door");

  public static final Identifier ANIMATED_LEAF_ID =
      Identifier.of(HeistCraft.MOD_ID, "animated_leaf_door");

  public static final Identifier DYED_ANIMATED_LEAF_ID =
      Identifier.of(HeistCraft.MOD_ID, "dyed_animated_leaf");

  public static final Identifier PET_DOOR_ID = Identifier.of(HeistCraft.MOD_ID, "pet_door");

  public static final Identifier SALOON_DOOR_ID = Identifier.of(HeistCraft.MOD_ID, "saloon_door");

  public static final Identifier HATCH_ID = Identifier.of(HeistCraft.MOD_ID, "hatch");

  private static BlockEntityType<SlidingDoorBlockEntity> slidingDoor;
  private static BlockEntityType<DyedDoorBlockEntity> dyedDoor;
  private static BlockEntityType<DyedSlidingDoorBlockEntity> dyedSlidingDoor;
  private static BlockEntityType<AutomaticDoorBlockEntity> automaticDoor;
  private static BlockEntityType<AnimatedLeafBlockEntity> animatedLeaf;
  private static BlockEntityType<DyedAnimatedLeafBlockEntity> dyedAnimatedLeaf;
  private static BlockEntityType<PetDoorBlockEntity> petDoor;
  private static BlockEntityType<SaloonDoorBlockEntity> saloonDoor;
  private static BlockEntityType<HatchBlockEntity> hatch;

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
    animatedLeaf =
        register(
            ANIMATED_LEAF_ID,
            AnimatedLeafBlockEntity::new,
            Stream.concat(
                    Arrays.stream(
                        blocks(
                            doors,
                            block ->
                                block instanceof AnimatedLeafDoor
                                    && !(block instanceof DyedDoorBlock)
                                    && !(block instanceof PetDoorBlock))),
                    Stream.of(VaultBlocks.sealedDoor()))
                .toArray(Block[]::new));
    dyedAnimatedLeaf =
        register(
            DYED_ANIMATED_LEAF_ID,
            DyedAnimatedLeafBlockEntity::new,
            blocks(doors, DyedDoorBlock.class::isInstance));
    petDoor =
        register(
            PET_DOOR_ID, PetDoorBlockEntity::new, blocks(doors, PetDoorBlock.class::isInstance));
    saloonDoor =
        register(
            SALOON_DOOR_ID,
            SaloonDoorBlockEntity::new,
            blocks(doors, SaloonDoorBlock.class::isInstance));
  }

  public static void registerHatches(final List<RegisteredHatch> hatches) {
    hatch =
        register(
            HATCH_ID,
            HatchBlockEntity::new,
            hatches.stream().map(RegisteredHatch::block).toArray(Block[]::new));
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

  public static BlockEntityType<AnimatedLeafBlockEntity> animatedLeaf() {
    return registered(animatedLeaf);
  }

  public static BlockEntityType<DyedAnimatedLeafBlockEntity> dyedAnimatedLeaf() {
    return registered(dyedAnimatedLeaf);
  }

  public static BlockEntityType<PetDoorBlockEntity> petDoor() {
    return registered(petDoor);
  }

  public static BlockEntityType<SaloonDoorBlockEntity> saloonDoor() {
    return registered(saloonDoor);
  }

  public static BlockEntityType<HatchBlockEntity> hatch() {
    return registered(hatch);
  }

  private static <T extends BlockEntity> BlockEntityType<T> registered(
      final BlockEntityType<T> type) {
    if (type == null) {
      throw new IllegalStateException("Block entity types are not registered yet");
    }
    return type;
  }
}
