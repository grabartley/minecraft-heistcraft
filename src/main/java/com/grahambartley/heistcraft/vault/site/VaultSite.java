package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public record VaultSite(
    long key,
    RegistryKey<VaultType> type,
    BlockBox bounds,
    List<BlockBox> wards,
    BlockPos entrance,
    Map<VaultFixture, List<BlockPos>> fixtures,
    VaultRun run,
    VaultShift shift) {

  public static final Codec<VaultSite> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("key").forGetter(VaultSite::key),
                      VaultTypes.KEY_CODEC.fieldOf("type").forGetter(VaultSite::type),
                      BlockBox.CODEC.fieldOf("bounds").forGetter(VaultSite::bounds),
                      BlockBox.CODEC.listOf().fieldOf("wards").forGetter(VaultSite::wards),
                      BlockPos.CODEC.fieldOf("entrance").forGetter(VaultSite::entrance),
                      Codec.unboundedMap(VaultFixture.CODEC, BlockPos.CODEC.listOf())
                          .fieldOf("fixtures")
                          .forGetter(VaultSite::fixtures),
                      VaultRun.CODEC.fieldOf("run").forGetter(VaultSite::run),
                      VaultShift.CODEC
                          .optionalFieldOf("shift", VaultShift.FIRST)
                          .forGetter(VaultSite::shift))
                  .apply(instance, VaultSite::new));

  public static VaultSite fresh(
      final ChunkPos start,
      final RegistryKey<VaultType> type,
      final BlockBox bounds,
      final List<BlockBox> wards,
      final BlockPos entrance) {
    return new VaultSite(
        start.toLong(),
        type,
        bounds,
        List.copyOf(wards),
        entrance,
        Map.of(),
        VaultRun.quiet(),
        VaultShift.FIRST);
  }

  public boolean contains(final BlockPos pos) {
    return bounds.contains(pos);
  }

  public boolean warded(final BlockPos pos) {
    return !run.retired() && wards.stream().anyMatch(ward -> ward.contains(pos));
  }

  public List<BlockPos> fixtures(final VaultFixture fixture) {
    return fixtures.getOrDefault(fixture, List.of());
  }

  public List<BlockPos> fixturesIn(final VaultFixture fixture, final ChunkPos chunk) {
    return fixtures(fixture).stream().filter(pos -> new ChunkPos(pos).equals(chunk)).toList();
  }

  public VaultSite withRun(final VaultRun updated) {
    return new VaultSite(key, type, bounds, wards, entrance, fixtures, updated, shift);
  }

  public VaultSite withShift(final VaultShift updated) {
    return new VaultSite(key, type, bounds, wards, entrance, fixtures, run, updated);
  }

  public VaultSite withEntrance(final BlockPos updated) {
    return new VaultSite(key, type, bounds, wards, updated, fixtures, run, shift);
  }

  public VaultSite withFixture(final VaultFixture fixture, final BlockPos pos) {
    final Map<VaultFixture, List<BlockPos>> merged = new HashMap<>(fixtures);
    final Set<BlockPos> positions = new HashSet<>(fixtures(fixture));
    positions.add(pos.toImmutable());
    merged.put(fixture, List.copyOf(positions));
    return new VaultSite(key, type, bounds, wards, entrance, Map.copyOf(merged), run, shift);
  }
}
