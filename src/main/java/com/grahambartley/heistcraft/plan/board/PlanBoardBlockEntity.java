package com.grahambartley.heistcraft.plan.board;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public final class PlanBoardBlockEntity extends BlockEntity {

  private static final String KEY_BLUEPRINT = "blueprint";
  private static final String KEY_PINNED_BY = "pinned_by";

  private ItemStack blueprint = ItemStack.EMPTY;
  private UUID pinnedBy;

  public PlanBoardBlockEntity(final BlockPos pos, final BlockState state) {
    super(PlanBoards.blockEntity(), pos, state);
  }

  public ItemStack blueprint() {
    return blueprint;
  }

  public Optional<UUID> pinnedBy() {
    return Optional.ofNullable(pinnedBy);
  }

  public void pin(final ItemStack stack, final UUID player) {
    blueprint = stack;
    pinnedBy = player;
    markDirty();
  }

  public ItemStack unpin() {
    final ItemStack taken = blueprint;
    blueprint = ItemStack.EMPTY;
    pinnedBy = null;
    markDirty();
    return taken;
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    if (!blueprint.isEmpty()) {
      nbt.put(KEY_BLUEPRINT, blueprint.encode(registries));
    }
    if (pinnedBy != null) {
      nbt.putUuid(KEY_PINNED_BY, pinnedBy);
    }
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    blueprint = ItemStack.fromNbtOrEmpty(registries, nbt.getCompound(KEY_BLUEPRINT));
    pinnedBy = nbt.containsUuid(KEY_PINNED_BY) ? nbt.getUuid(KEY_PINNED_BY) : null;
  }
}
