package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultGarrisonTest {

  private static final BlockPos AT = new BlockPos(4, 64, 4);

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "TURNKEY_POST, true",
    "BELLRINGER_POST, true",
    "CLERK_POST, true",
    "BAILIFF_POST, true",
    "BOSS_POST, false",
    "BARRACKS, false",
    "SEALED_DOOR, false"
  })
  @DisplayName("guards hold every post but the boss's")
  void guardPosts(final VaultFixture fixture, final boolean held) {
    final VaultSite site =
        VaultSite.fresh(
                new ChunkPos(0, 0),
                VaultTypes.WAYSTATION,
                new BlockBox(0, 60, 0, 16, 80, 16),
                List.of(),
                BlockPos.ORIGIN)
            .withFixture(fixture, AT);
    assertEquals(held ? List.of(AT) : List.of(), VaultGarrison.guardPosts(site));
  }
}
