package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WayOutWalkTest {

  private static final char SOLID = '#';
  private static final char LADDER = 'H';

  private record Slice(List<String> rows) implements WayOutWalk.Terrain {

    static Slice of(final String topDown) {
      return new Slice(topDown.lines().toList());
    }

    private char at(final BlockPos pos) {
      final int row = rows.size() - 1 - pos.getY();
      final boolean inside =
          pos.getZ() == 0
              && row >= 0
              && row < rows.size()
              && pos.getX() >= 0
              && pos.getX() < rows.get(row).length();
      return inside ? rows.get(row).charAt(pos.getX()) : SOLID;
    }

    @Override
    public boolean clear(final BlockPos pos) {
      return at(pos) != SOLID;
    }

    @Override
    public boolean holdsUp(final BlockPos pos) {
      return at(pos) == SOLID;
    }

    @Override
    public boolean climbable(final BlockPos pos) {
      return at(pos) == LADDER;
    }

    Optional<BlockPos> walk(final int x, final int y, final int past) {
      return new WayOutWalk(this).nearest(new BlockPos(x, y, 0), feet -> feet.getX() > past);
    }
  }

  @Test
  @DisplayName("a walk ends at the first place to stand past the edge")
  void walksOut() {
    final Slice hall =
        Slice.of("""
            ......
            ......
            ######
            """);

    assertEquals(Optional.of(new BlockPos(4, 1, 0)), hall.walk(0, 1, 3));
  }

  @Test
  @DisplayName("a wall with no way through ends the walk")
  void walls() {
    final Slice shut =
        Slice.of("""
            ..#...
            ..#...
            ######
            """);

    assertEquals(Optional.empty(), shut.walk(0, 1, 3));
  }

  @Test
  @DisplayName("a gap one block high is too low to walk through")
  void lowGaps() {
    final Slice low =
        Slice.of("""
            ..#...
            ......
            ######
            """);

    assertEquals(Optional.empty(), low.walk(0, 1, 3));
  }

  @Test
  @DisplayName("steps one block high are climbed, and two are not")
  void steps() {
    final Slice stairs =
        Slice.of(
            """
            .....
            .....
            .....
            ..###
            .####
            #####
            """);
    final Slice ledge =
        Slice.of(
            """
            .....
            .....
            ..###
            ..###
            #####
            """);

    assertEquals(Optional.of(new BlockPos(3, 3, 0)), stairs.walk(0, 1, 2));
    assertEquals(Optional.empty(), ledge.walk(0, 1, 2));
  }

  @Test
  @DisplayName("a drop is taken only when it does no harm")
  void drops() {
    final Slice threeDown =
        Slice.of(
            """
            ....
            ....
            ##..
            ##..
            ##..
            ####
            """);
    final Slice fourDown =
        Slice.of(
            """
            ....
            ....
            ##..
            ##..
            ##..
            ##..
            ####
            """);

    assertEquals(Optional.of(new BlockPos(2, 1, 0)), threeDown.walk(0, 4, 1));
    assertEquals(Optional.empty(), fourDown.walk(0, 5, 1));
  }

  @Test
  @DisplayName("a ladder is climbed up a shaft and down again")
  void ladders() {
    final Slice shaft =
        Slice.of(
            """
            ......
            ......
            #H####
            #H####
            #H####
            .H####
            .H####
            ######
            """);

    assertEquals(Optional.of(new BlockPos(3, 6, 0)), shaft.walk(0, 1, 2));
    assertEquals(
        Optional.of(new BlockPos(0, 1, 0)),
        new WayOutWalk(shaft)
            .nearest(new BlockPos(4, 6, 0), feet -> feet.getX() == 0 && feet.getY() == 1));
  }
}
