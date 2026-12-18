package com.grahambartley.heistcraft.client.gui.heat;

import com.grahambartley.heistcraft.network.CoverPayload;
import com.grahambartley.heistcraft.network.VaultHeatPayload;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.ArrayList;
import java.util.List;

public final class HeatReadout {

  public static final int MOST_LINES = 3;
  public static final int JOLT_TICKS = 8;

  private VaultHeatPayload reading = VaultHeatPayload.OUTSIDE;
  private CoverPayload cover = CoverPayload.NONE;
  private final List<HeatRiseLine> lines = new ArrayList<>();
  private long joltedAt = Long.MIN_VALUE / 2;

  public void receive(final VaultHeatPayload received, final long now) {
    reading = received;
    if (!received.inside()) {
      lines.clear();
      cover = CoverPayload.NONE;
      return;
    }
    if (received.rise() > 0) {
      joltedAt = now;
      received.source().ifPresent(source -> add(source, received.rise(), now));
    }
  }

  private void add(final HeatSource source, final int rise, final long now) {
    lines.removeIf(line -> line.goneBy(now));
    for (int index = 0; index < lines.size(); index++) {
      if (lines.get(index).source() == source) {
        lines.add(lines.remove(index).plus(rise, now));
        return;
      }
    }
    lines.add(new HeatRiseLine(source, rise, now));
    if (lines.size() > MOST_LINES) {
      lines.removeFirst();
    }
  }

  public void receiveCover(final CoverPayload received) {
    cover = received;
  }

  public VaultHeatPayload reading() {
    return reading;
  }

  public CoverPayload cover() {
    return cover;
  }

  public List<HeatRiseLine> linesAt(final long now) {
    lines.removeIf(line -> line.goneBy(now));
    return List.copyOf(lines);
  }

  public int joltAt(final long now) {
    final long since = now - joltedAt;
    return since >= JOLT_TICKS ? 0 : (since % 2 == 0 ? 1 : -1);
  }

  public void clear() {
    reading = VaultHeatPayload.OUTSIDE;
    cover = CoverPayload.NONE;
    lines.clear();
  }
}
