package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.DataResult;
import java.util.List;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorStructureLinkTest {

  private static List<DoorStructureLink> links() {
    return List.of(
        new DoorStructureLink.Controller(
            new DoorStructure(new BlockPos(4, -60, -7), Direction.NORTH, 4, 5, 2)),
        new DoorStructureLink.Controller(
            new DoorStructure(new BlockPos(0, 0, 0), Direction.WEST, 1, 2, 1)),
        new DoorStructureLink.Member(new BlockPos(-30000000, 319, 30000000)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("links")
  @DisplayName("a link survives the round trip the world save puts it through")
  void aLinkSurvivesTheRoundTrip(final DoorStructureLink link) {
    final DataResult<NbtElement> encoded =
        DoorStructureLink.CODEC.encodeStart(NbtOps.INSTANCE, link);

    assertTrue(encoded.result().isPresent(), "encoding failed: " + encoded.error());
    final DataResult<DoorStructureLink> decoded =
        DoorStructureLink.CODEC.parse(NbtOps.INSTANCE, encoded.result().orElseThrow());

    assertTrue(decoded.result().isPresent(), "decoding failed: " + decoded.error());
    assertEquals(link, decoded.result().orElseThrow());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("links")
  @DisplayName("a controller and a member stay distinguishable once written")
  void aControllerAndAMemberStayDistinguishable(final DoorStructureLink link) {
    final DoorStructureLink decoded =
        DoorStructureLink.CODEC
            .parse(
                NbtOps.INSTANCE,
                DoorStructureLink.CODEC.encodeStart(NbtOps.INSTANCE, link).result().orElseThrow())
            .result()
            .orElseThrow();

    assertEquals(link.getClass(), decoded.getClass());
  }
}
