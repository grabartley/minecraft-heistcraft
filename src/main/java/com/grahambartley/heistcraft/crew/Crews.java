package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

public final class Crews extends PersistentState {

  private static final String SAVED_DATA_ID = HeistCraft.MOD_ID + "_crews";
  private static final String KEY_CREWS = "crews";

  private static final PersistentState.Type<Crews> TYPE =
      new PersistentState.Type<>(Crews::new, Crews::read, DataFixTypes.LEVEL);

  private final CrewRoster roster = new CrewRoster(UUID::randomUUID);

  public static Crews of(final MinecraftServer server) {
    return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVED_DATA_ID);
  }

  public CrewRoster roster() {
    return roster;
  }

  public CrewOutcome change(final Function<CrewRoster, CrewOutcome> change) {
    final CrewOutcome outcome = change.apply(roster);
    if (outcome.succeeded()) {
      markDirty();
    }
    return outcome;
  }

  public void dropPlans(final DimensionKey site) {
    if (roster.dropPlans(site)) {
      markDirty();
    }
  }

  @Override
  public NbtCompound writeNbt(
      final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final NbtList list = new NbtList();
    for (final Crew crew : roster.all()) {
      Crew.CODEC
          .encodeStart(NbtOps.INSTANCE, crew)
          .resultOrPartial(problem -> HeistCraft.LOGGER.error("Crew not saved: {}", problem))
          .ifPresent(list::add);
    }
    nbt.put(KEY_CREWS, list);
    return nbt;
  }

  public static Crews read(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    final Crews loaded = new Crews();
    for (final NbtElement element : nbt.getList(KEY_CREWS, NbtElement.COMPOUND_TYPE)) {
      Crew.CODEC
          .parse(NbtOps.INSTANCE, element)
          .resultOrPartial(problem -> HeistCraft.LOGGER.error("Crew lost: {}", problem))
          .ifPresent(crew -> restore(loaded, crew));
    }
    return loaded;
  }

  private static void restore(final Crews loaded, final Crew crew) {
    try {
      loaded.roster.restore(crew);
    } catch (final IllegalArgumentException ex) {
      HeistCraft.LOGGER.error("Crew lost: {}", ex.getMessage());
    }
  }
}
