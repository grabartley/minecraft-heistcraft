package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ThermalDrillBlockEntityTest {

  private static final BlockPos DOOR = new BlockPos(3, 64, -7);
  private static final RegistryWrapper.WrapperLookup REGISTRIES = DynamicRegistryManager.EMPTY;

  @BeforeAll
  static void register() {
    VaultKit.register();
  }

  private static ThermalDrillBlockEntity drill() {
    return new ThermalDrillBlockEntity(BlockPos.ORIGIN, VaultKit.drillBlock().getDefaultState());
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 1", "1, 0.9", "2, 0.8", "3, 0.7"})
  @DisplayName("a drill comes back from a save with its placer's share of the time")
  void saved(final int rank, final double share) {
    final UUID placer = UUID.randomUUID();
    final ServerPlayerEntity player = SkilledPlayers.knowing("loud/drill_hand", rank);
    when(player.getUuid()).thenReturn(placer);
    final ThermalDrillBlockEntity placed = drill();
    placed.mountedBy(player, DOOR);
    placed.advanceTo(41);
    final NbtCompound save = placed.createNbt(REGISTRIES);
    final ThermalDrillBlockEntity loaded = drill();
    loaded.read(save, REGISTRIES);
    assertEquals(share, loaded.timeShare(), 1e-9);
    assertEquals(41, loaded.seconds());
    assertEquals(Optional.of(DOOR), loaded.door());
    assertEquals(Optional.of(placer), loaded.mountedBy());
  }

  @Test
  @DisplayName("a drill saved with no share takes the usual time")
  void noShare() {
    final ThermalDrillBlockEntity loaded = drill();
    loaded.read(new NbtCompound(), REGISTRIES);
    assertEquals(1.0, loaded.timeShare());
  }
}
