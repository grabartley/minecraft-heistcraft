package com.grahambartley.heistcraft.client.gui.blueprint;

import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public record BlueprintLayout(
    List<Integer> floors, int minX, int minZ, double scale, int left, int top) {

  public BlueprintLayout {
    floors = List.copyOf(floors);
  }

  public static BlueprintLayout of(
      final BlueprintRecord record, final int left, final int top, final int size) {
    final List<Integer> floors =
        record.rooms().stream().map(room -> room.box().getMinY()).distinct().sorted().toList();
    final Optional<BlockBox> bounds = boundsOf(record);
    if (bounds.isEmpty()) {
      return new BlueprintLayout(floors, 0, 0, 1.0, left, top);
    }
    final BlockBox box = bounds.get();
    final int spanX = box.getBlockCountX();
    final int spanZ = box.getBlockCountZ();
    final double scale = (double) size / Math.max(spanX, spanZ);
    final int padX = (int) Math.round((size - spanX * scale) / 2.0);
    final int padZ = (int) Math.round((size - spanZ * scale) / 2.0);
    return new BlueprintLayout(
        floors, box.getMinX(), box.getMinZ(), scale, left + padX, top + padZ);
  }

  private static Optional<BlockBox> boundsOf(final BlueprintRecord record) {
    final Stream<BlockBox> rooms = record.rooms().stream().map(CasedRoom::box);
    final Stream<BlockBox> stops =
        record.routes().stream()
            .map(GuardRoute::stops)
            .flatMap(List::stream)
            .map(stop -> BlockBox.create(stop, stop));
    return BlockBox.encompass(Stream.concat(rooms, stops).toList());
  }

  public int levels() {
    return Math.max(floors.size(), 1);
  }

  public int levelOf(final int y) {
    int level = 0;
    for (int index = 1; index < floors.size(); index++) {
      if (y >= floors.get(index)) {
        level = index;
      }
    }
    return level;
  }

  public boolean onLevel(final CasedRoom room, final int level) {
    return levelOf(room.box().getMinY()) == level;
  }

  public boolean onLevel(final BlockPos pos, final int level) {
    return levelOf(pos.getY()) == level;
  }

  public int screenX(final double x) {
    return left + (int) Math.floor((x - minX) * scale);
  }

  public int screenY(final double z) {
    return top + (int) Math.floor((z - minZ) * scale);
  }

  public int centreX(final BlockPos pos) {
    return screenX(pos.getX() + 0.5);
  }

  public int centreY(final BlockPos pos) {
    return screenY(pos.getZ() + 0.5);
  }

  public Rect rect(final BlockBox box) {
    return new Rect(
        screenX(box.getMinX()),
        screenY(box.getMinZ()),
        Math.max(screenX(box.getMaxX() + 1), screenX(box.getMinX()) + 1),
        Math.max(screenY(box.getMaxZ() + 1), screenY(box.getMinZ()) + 1));
  }

  public Optional<CasedRoom> roomAt(
      final List<CasedRoom> rooms, final int level, final double mouseX, final double mouseY) {
    return rooms.stream()
        .filter(room -> onLevel(room, level))
        .filter(room -> rect(room.box()).contains(mouseX, mouseY))
        .min(
            Comparator.comparingLong(
                room -> (long) room.box().getBlockCountX() * room.box().getBlockCountZ()));
  }

  public record Rect(int x1, int y1, int x2, int y2) {

    public boolean contains(final double x, final double y) {
      return x >= x1 && x < x2 && y >= y1 && y < y2;
    }
  }
}
