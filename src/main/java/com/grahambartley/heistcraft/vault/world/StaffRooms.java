package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class StaffRooms {

  private static final Map<StructureTemplate, List<Set<BlockPos>>> IN_TEMPLATE =
      Collections.synchronizedMap(new WeakHashMap<>());

  private StaffRooms() {}

  public static List<StaffRoom> of(
      final StructureTemplateManager templates,
      final List<StructurePiece> pieces,
      final List<VaultSocket> sockets) {
    final List<StaffRoom> rooms = new ArrayList<>();
    for (final StructurePiece piece : pieces) {
      if (piece instanceof PoolStructurePiece pool
          && pool.getPoolElement() instanceof SinglePoolElement single
          && !fills(sockets, piece.getBoundingBox())) {
        rooms.addAll(
            placed(
                VaultPieceCells.templateOf(single, templates), pool.getPos(), pool.getRotation()));
      }
    }
    rooms.addAll(inSockets(templates, sockets));
    return rooms;
  }

  static List<StaffRoom> rerolled(
      final StructureTemplateManager templates,
      final VaultSite site,
      final List<VaultSocket> sockets) {
    if (site.staffRooms().isEmpty()) {
      return List.of();
    }
    final List<StaffRoom> rooms = new ArrayList<>();
    for (final StaffRoom room : site.staffRooms()) {
      if (sockets.stream().noneMatch(socket -> socket.encloses(room.box()))) {
        rooms.add(room);
      }
    }
    rooms.addAll(inSockets(templates, sockets));
    return rooms;
  }

  public static List<StaffRoom> placed(
      final StructureTemplate template, final BlockPos origin, final BlockRotation rotation) {
    return IN_TEMPLATE.computeIfAbsent(template, TemplateCells::staffRooms).stream()
        .map(
            room ->
                StaffRoom.of(
                    room.stream()
                        .map(
                            pos ->
                                StructureTemplate.transformAround(
                                        pos, BlockMirror.NONE, rotation, BlockPos.ORIGIN)
                                    .add(origin))
                        .toList()))
        .toList();
  }

  private static List<StaffRoom> inSockets(
      final StructureTemplateManager templates, final List<VaultSocket> sockets) {
    return sockets.stream()
        .flatMap(
            socket ->
                placed(
                    templates.getTemplateOrBlank(socket.template()),
                    socket.pos(),
                    socket.rotation())
                    .stream())
        .toList();
  }

  private static boolean fills(final List<VaultSocket> sockets, final BlockBox box) {
    return sockets.stream().anyMatch(socket -> socket.box().equals(box));
  }
}
