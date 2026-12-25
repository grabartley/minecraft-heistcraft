package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;
import java.util.List;

public record CrewShares(List<Integer> percents) {

  public static final int LOWEST = 10;

  static final String KEY = "crewShareScale";

  private static final int HIGHEST = 100;
  private static final String SHARE_RISES = "heistcraft.heists.crew_share_rises";

  public static final List<Setting<Integer>> BY_CREW_SIZE =
      List.of(share(1, 100), share(2, 75), share(3, 60), share(4, 50), share(5, 45));

  public static final CrewShares DEFAULT = from(Setting::defaultValue);

  public CrewShares {
    if (percents.size() != BY_CREW_SIZE.size()) {
      throw new IllegalArgumentException(
          "Crew shares list " + BY_CREW_SIZE.size() + " crew sizes, not " + percents.size());
    }
    percents = List.copyOf(percents);
  }

  static CrewShares from(final SettingReader settings) {
    return new CrewShares(BY_CREW_SIZE.stream().map(settings::get).toList());
  }

  public int percentFor(final int crewSize) {
    return percents.get(Math.clamp(crewSize, 1, percents.size()) - 1);
  }

  private static Setting<Integer> share(final int crewSize, final int defaultPercent) {
    return Setting.integer(KEY + "." + crewSize, defaultPercent, LOWEST, HIGHEST)
        .unit(SettingUnit.PERCENT)
        .rule(CrewShares::neverRise, SHARE_RISES, CrewShares::lowerRises);
  }

  private static boolean neverRise(final ConfigValues values) {
    int most = HIGHEST;
    for (final Setting<Integer> share : BY_CREW_SIZE) {
      if (values.get(share) > most) {
        return false;
      }
      most = values.get(share);
    }
    return true;
  }

  private static ConfigValues lowerRises(final ConfigValues values) {
    ConfigValues lowered = values;
    int most = HIGHEST;
    for (final Setting<Integer> share : BY_CREW_SIZE) {
      most = Math.min(values.get(share), most);
      lowered = lowered.with(share, most);
    }
    return lowered;
  }
}
