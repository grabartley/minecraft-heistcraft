package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientStateSerializerTest {

  private static ClientState parse(final String json) {
    return ClientStateSerializer.fromJson(json).orElseThrow();
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("state written out and read back is the state that went in")
  void roundTrip(final boolean shown) {
    final ClientState original = new ClientState(shown, !shown, true);

    assertEquals(original, parse(ClientStateSerializer.toJson(original)));
  }

  @Test
  @DisplayName("the file is pretty printed, so it is readable if anyone opens it")
  void outputIsPrettyPrinted() {
    assertTrue(ClientStateSerializer.toJson(ClientState.DEFAULT).contains("\n"));
  }

  @Test
  @DisplayName("an empty object yields the defaults")
  void emptyObjectYieldsDefaults() {
    assertEquals(ClientState.DEFAULT, parse("{}"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"configScreenHintShown\":\"yes\"}",
        "{\"configScreenHintShown\":1}",
        "{\"configScreenHintShown\":null}",
        "{\"configScreenHintShown\":[]}",
        "{\"configScreenHintShown\":{}}"
      })
  @DisplayName("a value of the wrong type falls back to its default rather than failing the load")
  void wrongTypedValueFallsBackToDefault(final String json) {
    assertEquals(ClientState.DEFAULT, parse(json));
  }

  @Test
  @DisplayName("unknown values are ignored, so an older or newer file still loads")
  void unknownValuesAreIgnored() {
    assertEquals(ClientState.DEFAULT, parse("{\"somethingElse\":true}"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "not json", "{", "[1,2]", "\"a string\"", "7"})
  @DisplayName("text that is not a state object is reported as unreadable rather than guessed at")
  void unreadableTextIsRejected(final String json) {
    assertEquals(Optional.empty(), ClientStateSerializer.fromJson(json));
  }
}
