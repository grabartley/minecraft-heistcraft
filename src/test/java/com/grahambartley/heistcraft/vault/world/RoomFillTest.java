package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RoomFillTest {

  private static final char WALL = '#';
  private static final char DOOR = 'D';
  private static final char SCREEN = 'S';
  private static final char THIN_EAST_WALL = ']';

  private record Plan(String... rows) implements RoomFill.Cells {

    private char at(final BlockPos pos) {
      return pos.getY() == 1 ? rows[pos.getZ()].charAt(pos.getX()) : WALL;
    }

    @Override
    public boolean holds(final BlockPos pos) {
      return pos.getY() >= 0
          && pos.getY() <= 2
          && pos.getZ() >= 0
          && pos.getZ() < rows.length
          && pos.getX() >= 0
          && pos.getX() < rows[0].length();
    }

    @Override
    public boolean isDoorway(final BlockPos pos) {
      return at(pos) == DOOR;
    }

    @Override
    public boolean isScreen(final BlockPos pos) {
      return at(pos) == SCREEN;
    }

    @Override
    public boolean hasWallOn(final BlockPos pos, final Direction side) {
      return at(pos) == WALL || (at(pos) == THIN_EAST_WALL && side == Direction.EAST);
    }

    Optional<String> filledFrom(final int x, final int z) {
      return RoomFill.from(this, new BlockPos(x, 1, z)).map(this::drawn);
    }

    private String drawn(final Set<BlockPos> space) {
      final Set<BlockPos> left = new HashSet<>(space);
      final StringBuilder text = new StringBuilder();
      for (int z = 0; z < rows.length; z++) {
        for (int x = 0; x < rows[z].length(); x++) {
          text.append(left.remove(new BlockPos(x, 1, z)) ? 'o' : '.');
        }
        text.append('/');
      }
      assertEquals(Set.of(), left, "Only the middle layer is open");
      return text.toString();
    }
  }

  @Test
  @DisplayName("a room fills to its walls and stops at its door, which is not inside")
  void stopsAtTheDoor() {
    final Plan plan = new Plan("########", "#   D  #", "#   #  #", "########");
    assertEquals(Optional.of("......../.ooo..../.ooo..../......../"), plan.filledFrom(1, 1));
    assertEquals(Optional.of("......../.....oo./.....oo./......../"), plan.filledFrom(6, 2));
  }

  @Test
  @DisplayName("a room fills round a corner")
  void fillsRoundACorner() {
    final Plan plan = new Plan("#####", "# # #", "#   #", "#####");
    assertEquals(Optional.of("...../.o.o./.ooo./...../"), plan.filledFrom(1, 1));
  }

  @Test
  @DisplayName("a wall on one side of a cell keeps the fill in from both sides")
  void thinWall() {
    final Plan plan = new Plan("#####", "# ] #", "#####");
    assertEquals(Optional.of("...../.oo../...../"), plan.filledFrom(1, 1));
    assertEquals(Optional.of("...../...o./...../"), plan.filledFrom(3, 1));
  }

  @Test
  @DisplayName("a screen with only the room around it is part of the room")
  void takesInItsOwnScreens() {
    final Plan plan = new Plan("######", "# SS #", "#    #", "######");
    assertEquals(Optional.of("....../.oooo./.oooo./....../"), plan.filledFrom(1, 1));
  }

  @Test
  @DisplayName("a screen beside a door is part of the room and the door is not")
  void takesInAScreenBesideADoor() {
    final Plan plan = new Plan("######", "# SD #", "######");
    assertEquals(Optional.of("....../.oo.../....../"), plan.filledFrom(1, 1));
  }

  @ParameterizedTest
  @ValueSource(strings = {"# S  #", "# SS #"})
  @DisplayName("a screen that leads somewhere else is not inside, however deep it is")
  void leavesOutAScreenToElsewhere(final String row) {
    assertEquals(
        Optional.of("....../.o..../....../"), new Plan("######", row, "######").filledFrom(1, 1));
  }

  @Test
  @DisplayName("a screen on the edge of the plan is not inside")
  void leavesOutAScreenOnTheEdge() {
    assertEquals(Optional.of(".../.o./.../"), new Plan("###", "# S", "###").filledFrom(1, 1));
  }

  @Test
  @DisplayName("a space open to the outside is no room")
  void openToTheOutside() {
    assertEquals(Optional.empty(), new Plan("####", "#   ", "####").filledFrom(1, 1));
  }

  @Test
  @DisplayName("a fill that starts in a door or outside the plan finds no room")
  void badStart() {
    final Plan plan = new Plan("####", "#D #", "####");
    assertEquals(Optional.empty(), plan.filledFrom(1, 1));
    assertEquals(Optional.empty(), plan.filledFrom(9, 1));
  }
}
