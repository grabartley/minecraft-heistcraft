package com.grahambartley.heistcraft.client.glass;

import com.grahambartley.heistcraft.client.hold.HoldFill;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class GlassCuts {

  static final int TICKS_KEPT_AFTER_FULL = 40;

  private final Map<Integer, Showing> cuts = new HashMap<>();

  static final class Showing {

    private final GlassCutPayload cut;
    private final HoldFill fill = new HoldFill();
    private int ticksLeft;

    private Showing(final GlassCutPayload cut) {
      this.cut = cut;
      this.ticksLeft = cut.needed() - cut.ticks() + TICKS_KEPT_AFTER_FULL;
      fill.start(cut.needed(), cut.ticks());
    }

    GlassCutPayload cut() {
      return cut;
    }

    float progress(final float tickDelta) {
      return fill.progress(tickDelta);
    }

    private boolean expires() {
      fill.tick();
      ticksLeft--;
      return ticksLeft <= 0;
    }
  }

  void receive(final GlassCutPayload cut) {
    if (cut.over()) {
      cuts.remove(cut.cutter());
    } else {
      cuts.put(cut.cutter(), new Showing(cut));
    }
  }

  void tick() {
    cuts.values().removeIf(Showing::expires);
  }

  void clear() {
    cuts.clear();
  }

  Optional<Showing> by(final int cutter) {
    return Optional.ofNullable(cuts.get(cutter));
  }

  Collection<Showing> all() {
    return cuts.values();
  }
}
