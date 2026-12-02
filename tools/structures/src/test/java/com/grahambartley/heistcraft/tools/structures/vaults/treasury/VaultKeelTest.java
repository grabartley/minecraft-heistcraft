package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class VaultKeelTest {

  @Test
  void hangsAKeelUnderTheVaultRoom() {
    final Template t = VaultKeel.build("a");
    assertEquals("vault/black_treasury/vault_keel_a", t.path());
    assertEquals(List.of(35, 16, 35), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals("minecraft:polished_basalt[axis=y]", t.get(0, 15, 0));
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(17, 15, 17),
                "up",
                "treasury_keel",
                "treasury_room_bottom",
                "minecraft:empty",
                "minecraft:blackstone")),
        t.jigsaws());
  }
}
