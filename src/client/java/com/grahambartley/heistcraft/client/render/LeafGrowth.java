package com.grahambartley.heistcraft.client.render;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record LeafGrowth(List<List<Integer>> rows, List<List<Integer>> columns) {

  public static final LeafGrowth NONE = new LeafGrowth(List.of(), List.of());

  public record Place(int index, boolean grown) {

    public String token() {
      return grown ? "g" + index : Integer.toString(index);
    }
  }

  public LeafGrowth {
    rows = rows.stream().map(List::copyOf).toList();
    columns = columns.stream().map(List::copyOf).toList();
  }

  public static Optional<Place> place(
      final int cell, final int cells, final int composed, final List<List<Integer>> panels) {
    if (cells <= composed) {
      return Optional.of(new Place(cell, false));
    }
    if (panels.isEmpty()) {
      return Optional.empty();
    }
    final Map<Integer, Integer> added = new HashMap<>();
    for (int extra = 0; extra < cells - composed; extra++) {
      final List<Integer> panel = panels.get(extra % panels.size());
      added.merge(panel.get(extra / panels.size() % panel.size()), 1, Integer::sum);
    }
    int at = 0;
    for (int index = 0; index < composed; index++) {
      final int grown = added.getOrDefault(index, 0);
      if (cell < at + grown) {
        return Optional.of(new Place(index, true));
      }
      at += grown;
      if (cell == at) {
        return Optional.of(new Place(index, false));
      }
      at++;
    }
    return Optional.empty();
  }
}
