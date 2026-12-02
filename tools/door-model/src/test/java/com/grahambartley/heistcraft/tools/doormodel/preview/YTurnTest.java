package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.common.JsonWriter;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class YTurnTest {

  private static final String ELEMENT =
      "{\"from\":[1,2,3],\"to\":[4,5,6.5],"
          + "\"faces\":{\"north\":{\"texture\":\"#a\"},\"up\":{\"texture\":\"#a\",\"rotation\":270}},"
          + "\"rotation\":{\"origin\":[8,8,2],\"axis\":\"z\",\"angle\":22.5}}";

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "0|{\"from\":[1,2,3],\"to\":[4,5,6.5],\"faces\":{\"north\":{\"texture\":\"#a\"},"
            + "\"up\":{\"texture\":\"#a\",\"rotation\":270}},"
            + "\"rotation\":{\"origin\":[8,8,2],\"axis\":\"z\",\"angle\":22.5}}",
        "1|{\"from\":[9.5,2,1],\"to\":[13,5,4],\"faces\":{\"east\":{\"texture\":\"#a\",\"rotation\":0},"
            + "\"up\":{\"texture\":\"#a\",\"rotation\":0}},"
            + "\"rotation\":{\"origin\":[14,8,8],\"axis\":\"x\",\"angle\":-22.5}}",
        "2|{\"from\":[12,2,9.5],\"to\":[15,5,13],\"faces\":{\"south\":{\"texture\":\"#a\",\"rotation\":0},"
            + "\"up\":{\"texture\":\"#a\",\"rotation\":90}},"
            + "\"rotation\":{\"origin\":[8,8,14],\"axis\":\"z\",\"angle\":-22.5}}"
      })
  void turnsAQuarterAtATime(final int quarters, final String expected) {
    final Map<String, Object> element = Docs.map(JsonReader.parse(ELEMENT));
    assertEquals(expected, JsonWriter.compact(YTurn.turn(element, quarters)));
  }
}
