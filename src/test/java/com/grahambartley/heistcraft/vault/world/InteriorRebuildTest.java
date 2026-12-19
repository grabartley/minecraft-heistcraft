package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import java.util.List;
import java.util.Optional;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InteriorRebuildTest {

  private static final BlockBox END = new BlockBox(20, 1, 0, 36, 8, 13);
  private static final BlockBox SIDE = new BlockBox(0, 1, 20, 13, 8, 36);
  private static final BlockBox OLD_VAULT_WARD = VaultAdoption.insideJacket(END);
  private static final BlockBox CELLAR_WARD = new BlockBox(2, 1, 2, 8, 5, 8);
  private static final VaultRoom HALL =
      new VaultRoom("waystation.vault_hall", new BlockBox(2, 1, 2, 17, 7, 6));
  private static final VaultSite SITE =
      VaultSite.fresh(
              new ChunkPos(0, 0),
              VaultTypes.BANK,
              new BlockBox(0, 0, 0, 40, 10, 40),
              List.of(CELLAR_WARD, OLD_VAULT_WARD),
              BlockPos.ORIGIN)
          .withRooms(
              List.of(
                  HALL,
                  new VaultRoom("waystation.vault_room", END),
                  new VaultRoom("waystation.store_room", SIDE)));

  private static VaultSocket socket(final String place, final String variant, final BlockBox box) {
    return new VaultSocket(
        Identifier.of("heistcraft", "vault_rooms/waystation/" + place),
        Identifier.of("heistcraft", "vault_rooms/waystation/" + place + "/" + variant),
        new BlockPos(box.getMinX(), box.getMinY(), box.getMinZ()),
        BlockRotation.NONE,
        box,
        BlockPos.ORIGIN,
        StructureLiquidSettings.IGNORE_WATERLOGGING,
        List.of());
  }

  private static final List<VaultSocket> ROLLED =
      List.of(socket("end", "guard_room", END), socket("side", "vault_room_b", SIDE));

  @Test
  @DisplayName("the ward moves with the vault room and other wards stay")
  void wards() {
    assertEquals(
        List.of(CELLAR_WARD, VaultAdoption.insideJacket(SIDE)),
        InteriorRebuild.wards(SITE, ROLLED));
  }

  @Test
  @DisplayName("socket rooms are renamed for their new variants and other rooms stay")
  void rooms() {
    assertEquals(
        List.of(
            HALL,
            new VaultRoom("waystation.guard_room", END),
            new VaultRoom("waystation.vault_room", SIDE)),
        InteriorRebuild.rooms(SITE, ROLLED));
  }

  @Test
  @DisplayName("a rebuild is clipped to the chunk it runs in")
  void clipped() {
    assertEquals(
        Optional.of(new BlockBox(20, 1, 0, 31, 8, 13)),
        InteriorRebuild.clipped(END, new ChunkPos(1, 0)));
    assertEquals(
        Optional.of(new BlockBox(32, 1, 0, 36, 8, 13)),
        InteriorRebuild.clipped(END, new ChunkPos(2, 0)));
    assertEquals(Optional.empty(), InteriorRebuild.clipped(END, new ChunkPos(0, 0)));
  }
}
