package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.roll.InteriorSocket;
import com.grahambartley.heistcraft.vault.roll.RoomPick;
import com.grahambartley.heistcraft.vault.roll.RoomSpots;
import com.grahambartley.heistcraft.vault.roll.RoomVariant;
import com.grahambartley.heistcraft.vault.roll.SpotBlock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class RolledLayouts {

  public static final int ROLLS_PER_VAULT = 256;
  private static final String AIR = "minecraft:air";
  private static final long AUDIT_SEED = 0x5EED_A0D1_7L;
  private static final Comparator<PlacedPiece> SOCKET_ORDER =
      InteriorPlans.socketOrder(
          piece -> poolOf(piece.template()),
          piece -> new BlockPos(piece.originX(), piece.originY(), piece.originZ()));

  private final TemplateLibrary library;

  RolledLayouts(final TemplateLibrary library) {
    this.library = library;
  }

  public static boolean isRoom(final Template template) {
    return InteriorPlans.isRoomPath(template.path());
  }

  static String poolOf(final Template room) {
    return InteriorPlans.poolOf(Identifier.of(HeistCraft.MOD_ID, room.path())).toString();
  }

  static String groupOf(final String pool) {
    return InteriorPlans.groupOf(Identifier.of(pool));
  }

  List<Layout> of(final List<Layout> assembled) {
    final List<Layout> layouts = new ArrayList<>();
    final Set<String> vaults = new HashSet<>();
    final Set<String> hosts = new HashSet<>();
    for (final Layout layout : assembled) {
      if (sockets(layout).isEmpty()) {
        layouts.add(layout);
      } else if (vaults.add(layout.structure().vault())) {
        hosts.add(hostSignature(layout));
        layouts.addAll(everyVariant(layout));
        layouts.addAll(rolls(layout));
      } else if (hosts.add(hostSignature(layout))) {
        layouts.add(firstRoll(layout));
      }
    }
    return layouts;
  }

  List<Layout> everyVariant(final Layout host) {
    final List<PlacedPiece> sockets = sockets(host);
    final InteriorPlan plan = plan(host, sockets);
    final List<Layout> layouts = new ArrayList<>();
    for (int socket = 0; socket < sockets.size(); socket++) {
      final List<RoomVariant> variants = plan.sockets().get(socket).variants();
      for (int variant = 0; variant < variants.size(); variant++) {
        final int[] picks = filledAround(plan, socket, variant);
        if (picks.length > 0) {
          final String name = "#" + variants.get(variant).template();
          layouts.add(rebuilt(host, sockets, plan, kept(picks), name));
          layouts.add(rebuilt(host, sockets, plan, mostCleared(plan, picks), name + "#cleared"));
        }
      }
    }
    return layouts;
  }

  List<Layout> rolls(final Layout host) {
    final List<PlacedPiece> sockets = sockets(host);
    final InteriorPlan plan = plan(host, sockets);
    final List<Layout> layouts = new ArrayList<>();
    final Set<List<Integer>> seen = new HashSet<>();
    for (int roll = 0; roll < ROLLS_PER_VAULT; roll++) {
      final List<RoomPick> picks = InteriorRoll.roll(plan, InteriorRoll.seed(AUDIT_SEED, 0, roll));
      if (seen.add(picks.stream().map(RoomPick::variant).toList())) {
        layouts.add(rebuilt(host, sockets, plan, picks, "#roll" + roll));
      }
    }
    return layouts;
  }

  private Layout firstRoll(final Layout host) {
    final List<PlacedPiece> sockets = sockets(host);
    final InteriorPlan plan = plan(host, sockets);
    return rebuilt(
        host,
        sockets,
        plan,
        InteriorRoll.roll(plan, InteriorRoll.seed(AUDIT_SEED, 0, 0)),
        "#roll0");
  }

  static List<RoomPick> kept(final int[] picks) {
    return IntStream.of(picks).mapToObj(pick -> new RoomPick(pick, List.of())).toList();
  }

  static List<RoomPick> mostCleared(final InteriorPlan plan, final int[] picks) {
    final List<RoomPick> chosen = new ArrayList<>();
    for (int index = 0; index < picks.length; index++) {
      final RoomSpots spots = plan.sockets().get(index).variants().get(picks[index]).spots();
      final List<BlockPos> cleared = new ArrayList<>(spots.boxes());
      cleared.addAll(spots.posts());
      spots
          .patrols()
          .values()
          .forEach(routes -> routes.values().stream().skip(1).forEach(cleared::addAll));
      chosen.add(new RoomPick(picks[index], cleared));
    }
    return chosen;
  }

  static int[] filledAround(final InteriorPlan plan, final int socket, final int variant) {
    final List<InteriorSocket> sockets = plan.sockets();
    final Map<String, Integer> vaultRoomIn = new LinkedHashMap<>();
    if (sockets.get(socket).variants().get(variant).vaultRoom()) {
      vaultRoomIn.put(sockets.get(socket).group(), socket);
    }
    for (int other = 0; other < sockets.size(); other++) {
      if (other != socket && sockets.get(other).holdsVaultRoom()) {
        vaultRoomIn.putIfAbsent(sockets.get(other).group(), other);
      }
    }
    if (sockets.get(socket).holdsVaultRoom()
        && !vaultRoomIn.containsKey(sockets.get(socket).group())) {
      return new int[0];
    }
    final int[] picks = new int[sockets.size()];
    for (int index = 0; index < sockets.size(); index++) {
      final InteriorSocket each = sockets.get(index);
      final boolean vaultRoom = vaultRoomIn.getOrDefault(each.group(), -1) == index;
      picks[index] = index == socket ? variant : firstWhere(each, vaultRoom);
      if (picks[index] < 0 || each.variants().get(picks[index]).vaultRoom() != vaultRoom) {
        return new int[0];
      }
    }
    return picks;
  }

  private static int firstWhere(final InteriorSocket socket, final boolean vaultRoom) {
    final List<RoomVariant> variants = socket.variants();
    for (int index = 0; index < variants.size(); index++) {
      if (variants.get(index).vaultRoom() == vaultRoom) {
        return index;
      }
    }
    return -1;
  }

  private Layout rebuilt(
      final Layout host,
      final List<PlacedPiece> sockets,
      final InteriorPlan plan,
      final List<RoomPick> picks,
      final String suffix) {
    final List<PlacedPiece> pieces = new ArrayList<>(host.pieces());
    for (int index = 0; index < sockets.size(); index++) {
      final PlacedPiece socket = sockets.get(index);
      final RoomPick pick = picks.get(index);
      final String path = plan.sockets().get(index).variants().get(pick.variant()).template();
      final Template room = cleared(library.template(path).orElseThrow(), pick.cleared());
      pieces.set(
          pieces.indexOf(socket),
          new PlacedPiece(
              room, socket.turns(), socket.originX(), socket.originY(), socket.originZ()));
    }
    return new Layout(host.name() + suffix, host.structure(), List.copyOf(pieces), host.problems());
  }

  private InteriorPlan plan(final Layout host, final List<PlacedPiece> sockets) {
    final List<InteriorSocket> plan = new ArrayList<>();
    for (final PlacedPiece socket : sockets) {
      final String pool = poolOf(socket.template());
      final List<RoomVariant> variants =
          library.pool(pool).stream()
              .map(template -> new RoomVariant(template.path(), spots(template)))
              .toList();
      plan.add(new InteriorSocket(pool, groupOf(pool), variants));
    }
    return new InteriorPlan(plan, host.structure().boxes());
  }

  static RoomSpots spots(final Template template) {
    return RoomSpots.of(
        template.blocks().stream()
            .map(
                block ->
                    new SpotBlock(
                        new BlockPos(block.x(), block.y(), block.z()),
                        block.name(),
                        block.properties()))
            .toList());
  }

  public static Template cleared(final Template room, final List<BlockPos> cleared) {
    if (cleared.isEmpty()) {
      return room;
    }
    final Set<BlockPos> gone = new HashSet<>(cleared);
    final List<Template.Block> blocks =
        room.blocks().stream()
            .map(
                block ->
                    gone.contains(new BlockPos(block.x(), block.y(), block.z()))
                        ? new Template.Block(block.x(), block.y(), block.z(), AIR, Map.of(), null)
                        : block)
            .toList();
    return new Template(
        room.path(), room.sizeX(), room.sizeY(), room.sizeZ(), blocks, room.exemptions());
  }

  private static List<PlacedPiece> sockets(final Layout layout) {
    return layout.pieces().stream()
        .filter(piece -> isRoom(piece.template()))
        .sorted(SOCKET_ORDER)
        .toList();
  }

  private static String hostSignature(final Layout layout) {
    final StringBuilder text = new StringBuilder(layout.structure().name());
    for (final PlacedPiece piece : layout.pieces()) {
      text.append('|')
          .append(isRoom(piece.template()) ? poolOf(piece.template()) : piece.template().path())
          .append('@')
          .append(piece.turns())
          .append(',')
          .append(piece.originX())
          .append(',')
          .append(piece.originY())
          .append(',')
          .append(piece.originZ());
    }
    return text.toString();
  }
}
