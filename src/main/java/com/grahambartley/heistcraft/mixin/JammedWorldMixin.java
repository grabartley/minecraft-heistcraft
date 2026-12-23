package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import java.util.function.Supplier;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.MutableWorldProperties;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerWorld.class)
public abstract class JammedWorldMixin extends World {

  protected JammedWorldMixin(
      final MutableWorldProperties properties,
      final RegistryKey<World> registryRef,
      final DynamicRegistryManager registryManager,
      final RegistryEntry<DimensionType> dimension,
      final Supplier<Profiler> profiler,
      final boolean isClient,
      final boolean debugWorld,
      final long biomeAccess,
      final int maxChainedNeighborUpdates) {
    super(
        properties,
        registryRef,
        registryManager,
        dimension,
        profiler,
        isClient,
        debugWorld,
        biomeAccess,
        maxChainedNeighborUpdates);
  }

  @Override
  public int getEmittedRedstonePower(final BlockPos pos, final Direction direction) {
    return RedstoneJams.powerLeft(
        this, pos, direction, super.getEmittedRedstonePower(pos, direction));
  }

  @Override
  public int getEmittedRedstonePower(
      final BlockPos pos, final Direction direction, final boolean onlyFromGate) {
    return RedstoneJams.powerLeft(
        this, pos, direction, super.getEmittedRedstonePower(pos, direction, onlyFromGate));
  }
}
