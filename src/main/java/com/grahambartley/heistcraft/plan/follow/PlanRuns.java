package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.function.Consumer;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public final class PlanRuns extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_plan_runs";
  private static final String KEY_BOOK = "book";

  private static final PersistentState.Type<PlanRuns> TYPE =
      new PersistentState.Type<>(PlanRuns::new, PlanRuns::read, DataFixTypes.LEVEL);

  private final PlanRunBook book;

  public PlanRuns() {
    this(new PlanRunBook());
  }

  private PlanRuns(final PlanRunBook book) {
    this.book = book;
  }

  public static PlanRuns of(final MinecraftServer server) {
    return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public PlanRunBook book() {
    return book;
  }

  public void change(final Consumer<PlanRunBook> change) {
    change.accept(book);
    if (book.takeChanged()) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    PlanRunBook.CODEC
        .encodeStart(NbtOps.INSTANCE, book)
        .resultOrPartial(problem -> HeistCraft.LOGGER.error("Plan runs not saved: {}", problem))
        .ifPresent(encoded -> nbt.put(KEY_BOOK, encoded));
    return nbt;
  }

  public static PlanRuns read(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    return PlanRunBook.CODEC
        .parse(NbtOps.INSTANCE, nbt.get(KEY_BOOK))
        .resultOrPartial(problem -> HeistCraft.LOGGER.error("Plan runs lost: {}", problem))
        .map(PlanRuns::new)
        .orElseGet(PlanRuns::new);
  }
}
