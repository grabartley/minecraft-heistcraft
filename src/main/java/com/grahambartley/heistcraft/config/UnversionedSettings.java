package com.grahambartley.heistcraft.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Optional;

final class UnversionedSettings {

  private static final String HEISTS = "heists";
  private static final String HINT_SHOWN = "configScreenHintShown";
  private static final String SHOW_HINT = "showSettingsHint";

  private UnversionedSettings() {}

  static Optional<JsonObject> read(final JsonObject file) {
    final JsonObject settings = file.deepCopy();
    nameSharesByCrewSize(settings);
    askForTheHintUntilShown(settings);
    return Optional.of(settings);
  }

  private static void nameSharesByCrewSize(final JsonObject settings) {
    if (settings.get(HEISTS) instanceof JsonObject heists
        && heists.get(CrewShares.KEY) instanceof JsonArray listed) {
      final JsonObject shares = new JsonObject();
      for (int crewSize = 1; crewSize <= listed.size(); crewSize++) {
        shares.add(Integer.toString(crewSize), listed.get(crewSize - 1));
      }
      heists.add(CrewShares.KEY, shares);
    }
  }

  private static void askForTheHintUntilShown(final JsonObject settings) {
    final JsonElement shown = settings.remove(HINT_SHOWN);
    if (shown instanceof JsonPrimitive flag && flag.isBoolean()) {
      settings.addProperty(SHOW_HINT, !flag.getAsBoolean());
    }
  }
}
