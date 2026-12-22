package com.grahambartley.heistcraft.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WantedLookTest {

  private static WantedLook look(final String letters) {
    return new WantedLook(
        Arrays.stream(letters.split("")).map(Identifier::ofVanilla).toList(), Optional.empty());
  }

  @ParameterizedTest
  @CsvSource({
    "abcd,abcd,false",
    "abcd,xbcd,false",
    "abcd,abcx,false",
    "abcd,xbcx,true",
    "abcd,xycd,true",
    "abcd,wxyz,true"
  })
  @DisplayName("it takes two changed items of armour to look like someone else")
  void twoItemsFool(final String known, final String worn, final boolean fooled) {
    assertEquals(fooled, look(known).isFooledBy(look(worn)));
  }

  @Test
  @DisplayName("a different mount alone fools nobody")
  void mountsDoNotFool() {
    final WantedLook ridden =
        new WantedLook(look("abcd").armour(), Optional.of(Identifier.ofVanilla("horse")));
    assertEquals(false, look("abcd").isFooledBy(ridden));
  }

  @ParameterizedTest
  @CsvSource({"HEAD,xbcd", "CHEST,aycd", "LEGS,abzd", "FEET,abcw"})
  @DisplayName("a change in plain sight updates only the item that changed")
  void oneSlotChanges(final EquipmentSlot slot, final String expected) {
    assertEquals(look(expected), look("abcd").withSlot(slot, look("xyzw")));
  }
}
