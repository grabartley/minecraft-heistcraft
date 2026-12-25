package com.grahambartley.heistcraft.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

final class UnversionedSettings {

  private static final String HEISTS = "heists";
  private static final String HINT_SHOWN = "configScreenHintShown";
  private static final String SHOW_HINT = "showSettingsHint";

  private UnversionedSettings() {}

  static Optional<JsonObject> read(final JsonObject file) {
    final JsonObject settings = wholeNumbers(file).getAsJsonObject();
    nameSharesByCrewSize(settings);
    askForTheHintUntilShown(settings);
    return Optional.of(settings);
  }

  private static JsonElement wholeNumbers(final JsonElement saved) {
    return switch (saved) {
      case final JsonObject section -> {
        final JsonObject whole = new JsonObject();
        section.asMap().forEach((key, value) -> whole.add(key, wholeNumbers(value)));
        yield whole;
      }
      case final JsonArray list -> {
        final JsonArray whole = new JsonArray();
        list.forEach(value -> whole.add(wholeNumbers(value)));
        yield whole;
      }
      case final JsonPrimitive value when value.isNumber() -> withoutFraction(value);
      default -> saved;
    };
  }

  private static JsonPrimitive withoutFraction(final JsonPrimitive number) {
    final BigDecimal exact;
    try {
      exact = number.getAsBigDecimal();
    } catch (final NumberFormatException | ArithmeticException unreadable) {
      return new JsonPrimitive(number.getAsString());
    }
    if (exact.scale() <= 0) {
      return number;
    }
    return new JsonPrimitive(
        exact.precision() <= exact.scale()
            ? BigDecimal.ZERO
            : exact.setScale(0, RoundingMode.DOWN));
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
