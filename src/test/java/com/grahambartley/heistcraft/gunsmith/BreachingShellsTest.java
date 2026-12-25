package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.protection.TestBreakers;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BreachingShellsTest {

  private static final Vec3d MUZZLE = new Vec3d(0.0, 65.5, 0.0);

  private static final BlockPos STRUCK = new BlockPos(1, 65, 0);
  private static final BlockPos LOCK = new BlockPos(0, 64, 0);

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @AfterEach
  void reset() {
    TestBreakers.reset();
  }

  @ParameterizedTest(name = "{0} blocks off")
  @CsvSource({"0.5, true", "3.99, true", "4.01, false", "12, false"})
  @DisplayName("a breaching shell opens a door it hits within 4 blocks of where it was fired")
  void reach(final double blocks, final boolean breaches) {
    assertEquals(
        breaches,
        BreachingShells.breaches(
            new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)),
            MUZZLE,
            MUZZLE.add(0.0, 0.0, blocks)));
  }

  @ParameterizedTest
  @EnumSource(value = Round.class, names = "BREACHING_SHELL", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("no other round opens a door")
  void otherRounds(final Round round) {
    assertFalse(
        BreachingShells.breaches(
            new ItemStack(Gunsmithing.round(round)), MUZZLE, MUZZLE.add(0.0, 0.0, 1.0)));
  }

  @ParameterizedTest(name = "{0}, door hit {1}, lock {2}")
  @CsvSource({
    "SURVIVAL, true, true, true",
    "SURVIVAL, false, true, false",
    "SURVIVAL, true, false, false",
    "ADVENTURE, true, true, false"
  })
  @DisplayName("a player breaches only a door they could break, where it is hit and at its lock")
  void protectedDoors(
      final GameMode mode,
      final boolean struckOpen,
      final boolean lockOpen,
      final boolean allowed) {
    final ServerPlayerEntity player = TestBreakers.playing(mode);
    final ServerWorld world =
        TestBreakers.worldLetting(
            player,
            Stream.of(
                    struckOpen ? Optional.of(STRUCK) : Optional.<BlockPos>empty(),
                    lockOpen ? Optional.of(LOCK) : Optional.<BlockPos>empty())
                .flatMap(Optional::stream)
                .toArray(BlockPos[]::new));
    assertEquals(allowed, BreachingShells.mayBreach(world, player, STRUCK, LOCK));
  }

  static Stream<Arguments> claims() {
    return Stream.of(
        Arguments.of("neither", List.of(), true),
        Arguments.of("where it is hit", List.of(STRUCK), false),
        Arguments.of("at its lock", List.of(LOCK), false),
        Arguments.of("both", List.of(STRUCK, LOCK), false));
  }

  @ParameterizedTest(name = "claimed {0}")
  @MethodSource("claims")
  @DisplayName("another mod's claim over either end of a wide door keeps it shut")
  void claimedDoors(final String where, final List<BlockPos> claimed, final boolean allowed) {
    claimed.forEach(TestBreakers::claim);
    final ServerPlayerEntity player = TestBreakers.playing(GameMode.SURVIVAL);
    assertEquals(
        allowed,
        BreachingShells.mayBreach(
            TestBreakers.worldLetting(player, STRUCK, LOCK), player, STRUCK, LOCK));
  }

  @Test
  @DisplayName("a mob's shell is not held to a player's build rights")
  void mobs() {
    assertTrue(
        BreachingShells.mayBreach(
            mock(ServerWorld.class), mock(LivingEntity.class), BlockPos.ORIGIN, BlockPos.ORIGIN));
  }

  @Test
  @DisplayName("a shot with no round opens nothing")
  void noRound() {
    assertFalse(BreachingShells.breaches(ItemStack.EMPTY, MUZZLE, MUZZLE));
  }
}
