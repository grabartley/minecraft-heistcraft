package com.grahambartley.heistcraft.tools.structures.world;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public record RoomSocket(String vault, String socket) {

  public static final String FOLDER = "vault_rooms/";
  public static final int FEWEST_ROOMS = 3;
  public static final int FEWEST_VAULT_PLACES = 2;
  public static final int FEWEST_POSTS = 1;
  public static final int MOST_POSTS = 3;
  private static final String BOX = "box_";
  private static final String POST = "_post";
  private static final String VAULT_ROOM = "vault_room";

  public static void check(final Map<String, List<Template>> pools) {
    final Map<String, Integer> vaultPlaces = new TreeMap<>();
    pools.forEach(
        (pool, rooms) -> {
          final String path = pool.substring(pool.indexOf(':') + 1);
          if (!path.startsWith(FOLDER)) {
            return;
          }
          final String group = path.substring(0, path.lastIndexOf('/'));
          vaultPlaces.merge(group, 0, Integer::sum);
          if (rooms.size() < FEWEST_ROOMS) {
            throw new IllegalStateException(
                pool + " needs at least " + FEWEST_ROOMS + " rooms, not " + rooms.size());
          }
          final Template first = rooms.getFirst();
          for (final Template room : rooms) {
            if (room.sizeX() != first.sizeX()
                || room.sizeY() != first.sizeY()
                || room.sizeZ() != first.sizeZ()) {
              throw new IllegalStateException(
                  room.path() + " is not the same size as " + first.path() + " in " + pool);
            }
            if (room.fixtures().stream().noneMatch(fixture -> fixture.kind().startsWith(BOX))) {
              throw new IllegalStateException(room.path() + " marks no deposit box spots");
            }
            final long posts =
                room.fixtures().stream().filter(fixture -> fixture.kind().endsWith(POST)).count();
            if (posts < FEWEST_POSTS || posts > MOST_POSTS) {
              throw new IllegalStateException(
                  room.path()
                      + " marks "
                      + posts
                      + " guard posts, not "
                      + FEWEST_POSTS
                      + " to "
                      + MOST_POSTS);
            }
            final String odd = faceDifference(first, room);
            if (odd != null) {
              throw new IllegalStateException(
                  room.path()
                      + " shows a different outer face from "
                      + first.path()
                      + " at "
                      + odd);
            }
          }
          if (rooms.stream().anyMatch(room -> isVaultRoom(room.path()))) {
            vaultPlaces.merge(group, 1, Integer::sum);
          }
        });
    vaultPlaces.forEach(
        (group, places) -> {
          if (places < FEWEST_VAULT_PLACES) {
            throw new IllegalStateException(
                group + " needs the vault room in at least " + FEWEST_VAULT_PLACES + " sockets");
          }
        });
  }

  private static String faceDifference(final Template first, final Template room) {
    final int maxX = first.sizeX() - 1;
    final int maxY = first.sizeY() - 1;
    final int maxZ = first.sizeZ() - 1;
    for (int x = 0; x <= maxX; x++) {
      for (int y = 0; y <= maxY; y++) {
        for (int z = 0; z <= maxZ; z++) {
          final boolean face = x == 0 || y == 0 || z == 0 || x == maxX || y == maxY || z == maxZ;
          if (face && !Objects.equals(first.get(x, y, z), room.get(x, y, z))) {
            return x + " " + y + " " + z;
          }
        }
      }
    }
    return null;
  }

  public String pool() {
    return NAMESPACE + FOLDER + vault + "/" + socket;
  }

  public String path(final String variant) {
    return FOLDER + vault + "/" + socket + "/" + variant;
  }

  static boolean isVaultRoom(final String path) {
    final String name = path.substring(path.lastIndexOf('/') + 1);
    return name.equals(VAULT_ROOM) || name.startsWith(VAULT_ROOM + "_");
  }
}
