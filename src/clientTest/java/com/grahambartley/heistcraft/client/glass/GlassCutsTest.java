package com.grahambartley.heistcraft.client.glass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.GlassCutPayload;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GlassCutsTest {

  private static final int ANN = 1;
  private static final int BEN = 2;
  private static final int NEEDED = 40;
  private static final float CLOSE = 0.0001f;

  private final GlassCuts cuts = new GlassCuts();

  private static GlassCutPayload cut(final int cutter, final int ticks) {
    return new GlassCutPayload(cutter, new BlockPos(1, 2, 3), Direction.NORTH, 0.0f, NEEDED, ticks);
  }

  private void tick(final int ticks) {
    for (int tick = 0; tick < ticks; tick++) {
      cuts.tick();
    }
  }

  @Test
  @DisplayName("each player's cut fills on its own and ends on its own")
  void eachPlayersCutIsTheirOwn() {
    cuts.receive(cut(ANN, 0));
    tick(10);
    cuts.receive(cut(BEN, 0));
    tick(10);
    assertEquals(0.5f, cuts.by(ANN).orElseThrow().progress(0.0f), CLOSE);
    assertEquals(0.25f, cuts.by(BEN).orElseThrow().progress(0.0f), CLOSE);
    cuts.receive(GlassCutPayload.ended(ANN));
    assertTrue(cuts.by(ANN).isEmpty());
    assertTrue(cuts.by(BEN).isPresent());
  }

  @Test
  @DisplayName("a player who walks up late sees the cut as far on as it is")
  void aLateWatcherSeesTheCutAsFarOnAsItIs() {
    cuts.receive(cut(ANN, 30));
    assertEquals(0.75f, cuts.by(ANN).orElseThrow().progress(0.0f), CLOSE);
  }

  @Test
  @DisplayName("a cut whose end never arrives goes by itself")
  void aLostEndClearsItself() {
    cuts.receive(cut(ANN, 0));
    tick(NEEDED + GlassCuts.TICKS_KEPT_AFTER_FULL - 1);
    assertTrue(cuts.by(ANN).isPresent());
    tick(1);
    assertTrue(cuts.all().isEmpty());
  }
}
