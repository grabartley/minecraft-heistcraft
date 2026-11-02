package com.grahambartley.moredoors.gametest.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class KnownFaults {

  private static final String NOTE = " | ";

  private KnownFaults() {}

  public record Verdict(List<AuditFault> fresh, List<String> fixed) {

    public boolean passes() {
      return fresh.isEmpty() && fixed.isEmpty();
    }

    public String report() {
      final StringBuilder text = new StringBuilder();
      fresh.forEach(fault -> text.append("NEW ").append(fault.line()).append('\n'));
      fixed.forEach(
          key -> text.append("GONE, delete from the known faults: ").append(key).append('\n'));
      return text.toString();
    }
  }

  public static Set<String> keys(final List<String> lines) {
    final Set<String> keys = new TreeSet<>();
    for (final String line : lines) {
      if (!line.isBlank()) {
        final int note = line.indexOf(NOTE);
        keys.add(note < 0 ? line.strip() : line.substring(0, note).strip());
      }
    }
    return keys;
  }

  public static Verdict compare(final List<AuditFault> found, final Set<String> known) {
    final List<AuditFault> fresh = new ArrayList<>();
    final Set<String> left = new TreeSet<>(known);
    for (final AuditFault fault : found) {
      if (!left.remove(fault.key()) && !known.contains(fault.key())) {
        fresh.add(fault);
      }
    }
    return new Verdict(fresh, List.copyOf(left));
  }
}
