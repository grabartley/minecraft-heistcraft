package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import org.junit.jupiter.api.Test;

class BlockDocTest {

  @Test
  void isAFullCubeWithEveryFaceOnOneTexture() {
    final String face = "{\"uv\":[0,0,16,16],\"texture\":\"#all\"}";
    assertEquals(
        "{\"textures\":{\"all\":\"block/stone\"},\"elements\":[{\"from\":[0,0,0],"
            + "\"to\":[16,16,16],\"faces\":{\"north\":"
            + face
            + ",\"east\":"
            + face
            + ",\"south\":"
            + face
            + ",\"west\":"
            + face
            + ",\"up\":"
            + face
            + ",\"down\":"
            + face
            + "}}]}",
        JsonWriter.compact(BlockDoc.of("block/stone")));
  }
}
