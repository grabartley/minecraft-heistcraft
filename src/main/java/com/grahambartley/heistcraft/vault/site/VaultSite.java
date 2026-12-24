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
    VaultShift shift,
    int runs,
    List<VaultRoom> rooms,
    List<VaultSocket> sockets,
    List<StaffRoom> staffRooms) {

  public static final int NEARBY = 32;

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
                          .forGetter(VaultSite::shift),
                      Codec.INT.optionalFieldOf("runs", 0).forGetter(VaultSite::runs),
                      VaultRoom.CODEC
                          .listOf()
                          .optionalFieldOf("rooms", List.of())
                          .forGetter(VaultSite::rooms),
                      VaultSocket.CODEC
                          .listOf()
                          .optionalFieldOf("sockets", List.of())
                          .forGetter(VaultSite::sockets),
                      StaffRoom.CODEC
                          .listOf()
                          .optionalFieldOf("staff_rooms", List.of())
                          .forGetter(VaultSite::staffRooms))
                  .apply(instance, VaultSite::new));

  public VaultSite {
    wards = List.copyOf(wards);
    fixtures = Map.copyOf(fixtures);
    rooms = List.copyOf(rooms);
    sockets = List.copyOf(sockets);
    staffRooms = List.copyOf(staffRooms);
  }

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
        wards,
        entrance,
        Map.of(),
        VaultRun.quiet(),
        VaultShift.FIRST,
        0,
        List.of(),
        List.of(),
        List.of());
  }

  public boolean active() {
    return !run.retired();
  }

  public boolean contains(final BlockPos pos) {
    return bounds.contains(pos);
  }

  public BlockPos nearestInside(final BlockPos pos) {
    return new BlockPos(
        Math.clamp(pos.getX(), bounds.getMinX(), bounds.getMaxX()),
        Math.clamp(pos.getY(), bounds.getMinY(), bounds.getMaxY()),
        Math.clamp(pos.getZ(), bounds.getMinZ(), bounds.getMaxZ()));
  }

  public boolean nearby(final BlockPos pos) {
    return bounds.expand(NEARBY).contains(pos);
  }

  public boolean warded(final BlockPos pos) {
    return active() && wards.stream().anyMatch(ward -> ward.contains(pos));
  }

  public boolean staffOnly(final BlockPos pos) {
    return active() && staffRooms.stream().anyMatch(room -> room.contains(pos));
  }

  public List<BlockPos> fixtures(final VaultFixture fixture) {
    return fixtures.getOrDefault(fixture, List.of());
  }

  public List<BlockPos> fixturesIn(final VaultFixture fixture, final ChunkPos chunk) {
    return fixtures(fixture).stream().filter(pos -> new ChunkPos(pos).equals(chunk)).toList();
  }

  public VaultSite withRun(final VaultRun updated) {
    return new VaultSite(
        key,
        type,
        bounds,
        wards,
        entrance,
        fixtures,
        updated,
        shift,
        runs,
        rooms,
        sockets,
        staffRooms);
  }

  public VaultSite withShift(final VaultShift updated) {
    return new VaultSite(
        key,
        type,
        bounds,
        wards,
        entrance,
        fixtures,
        run,
        updated,
        runs,
        rooms,
        sockets,
        staffRooms);
  }

  public VaultSite withEntrance(final BlockPos updated) {
    return new VaultSite(
        key, type, bounds, wards, updated, fixtures, run, shift, runs, rooms, sockets, staffRooms);
  }

  public VaultSite withRooms(final List<VaultRoom> updated) {
    return new VaultSite(
        key,
        type,
        bounds,
        wards,
        entrance,
        fixtures,
        run,
        shift,
        runs,
        updated,
        sockets,
        staffRooms);
  }

  public VaultSite withSockets(final List<VaultSocket> updated) {
    return new VaultSite(
        key, type, bounds, wards, entrance, fixtures, run, shift, runs, rooms, updated, staffRooms);
  }

  public VaultSite withStaffRooms(final List<StaffRoom> updated) {
    return new VaultSite(
        key, type, bounds, wards, entrance, fixtures, run, shift, runs, rooms, sockets, updated);
  }

  public VaultSite withInterior(
      final List<BlockBox> updatedWards,
      final List<VaultRoom> updatedRooms,
      final List<VaultSocket> updatedSockets,
      final List<StaffRoom> updatedStaffRooms) {
    return new VaultSite(
        key,
        type,
        bounds,
        updatedWards,
        entrance,
        fixtures,
        run,
        shift,
        runs,
        updatedRooms,
        updatedSockets,
        updatedStaffRooms);
  }

  public VaultSite withoutFixturesIn(final BlockBox box) {
    final Map<VaultFixture, List<BlockPos>> kept = new HashMap<>();
    fixtures.forEach(
        (fixture, positions) ->
            kept.put(fixture, positions.stream().filter(pos -> !box.contains(pos)).toList()));
    return new VaultSite(
        key, type, bounds, wards, entrance, kept, run, shift, runs, rooms, sockets, staffRooms);
  }

  public VaultSite rearmed() {
    return new VaultSite(
        key,
        type,
        bounds,
        wards,
        entrance,
        fixtures,
        run.rearmed(),
        shift.nextArming(),
        runs + 1,
        rooms,
        sockets,
        staffRooms);
  }

  public VaultSite withFixture(final VaultFixture fixture, final BlockPos pos) {
    final Map<VaultFixture, List<BlockPos>> merged = new HashMap<>(fixtures);
    final Set<BlockPos> positions = new HashSet<>(fixtures(fixture));
    positions.add(pos.toImmutable());
    merged.put(fixture, List.copyOf(positions));
    return new VaultSite(
        key, type, bounds, wards, entrance, merged, run, shift, runs, rooms, sockets, staffRooms);
  }
}
