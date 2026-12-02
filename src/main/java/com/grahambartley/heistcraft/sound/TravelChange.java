package com.grahambartley.heistcraft.sound;

import java.util.List;
import java.util.Optional;

public record TravelChange(List<SoundCue> ended, Optional<SoundCue> began) {

  public static final TravelChange NONE = new TravelChange(List.of(), Optional.empty());
}
