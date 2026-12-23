package com.grahambartley.heistcraft.config;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public record CrewShares(List<Integer> percents) {

  public static final int LOWEST = 10;
  public static final int HIGHEST = 100;
  public static final int BIGGEST_LISTED_CREW = 5;
  public static final String RISING_KEY = "heistcraft.heists.crew_share_rises";

  public static final CrewShares DEFAULT = new CrewShares(List.of(100, 75, 60, 50, 45));

  public CrewShares {
    if (percents.size() != BIGGEST_LISTED_CREW) {
      throw new IllegalArgumentException(
          "Crew shares list " + BIGGEST_LISTED_CREW + " crew sizes, not " + percents.size());
    }
    percents = neverRising(percents);
  }

  public int percentFor(final int crewSize) {
    return percents.get(indexOf(crewSize));
  }

  public boolean risesWith(final int crewSize, final int percent) {
    final int index = indexOf(crewSize);
    return index > 0 && percent > percents.get(index - 1)
        || index < percents.size() - 1 && percent < percents.get(index + 1);
  }

  public CrewShares with(final int crewSize, final int percent) {
    final List<Integer> updated = new ArrayList<>(percents);
    updated.set(indexOf(crewSize), percent);
    return new CrewShares(updated);
  }

  public static List<Integer> listedSizes() {
    return IntStream.rangeClosed(1, BIGGEST_LISTED_CREW).boxed().toList();
  }

  private static int indexOf(final int crewSize) {
    return Math.clamp(crewSize, 1, BIGGEST_LISTED_CREW) - 1;
  }

  private static List<Integer> neverRising(final List<Integer> given) {
    final List<Integer> held = new ArrayList<>();
    int most = HIGHEST;
    for (final int percent : given) {
      most = Math.clamp(percent, LOWEST, most);
      held.add(most);
    }
    return List.copyOf(held);
  }
}
