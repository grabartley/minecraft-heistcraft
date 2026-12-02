package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.function.Predicate;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.poi.PointOfInterestType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LocksmithJobsTest {

  @SuppressWarnings("unchecked")
  private static RegistryEntry<PointOfInterestType> site(
      final RegistryKey<PointOfInterestType> key) {
    final RegistryEntry<PointOfInterestType> entry = mock(RegistryEntry.class);
    when(entry.matchesKey(any())).thenAnswer(call -> key.equals(call.getArgument(0)));
    return entry;
  }

  @ParameterizedTest(name = "bench {0}, enabled {1}, vanilla {2}")
  @CsvSource({
    "true,true,true,true",
    "true,false,true,false",
    "false,false,true,true",
    "false,true,false,false"
  })
  @DisplayName("only the bench goes quiet when locksmiths are off")
  void filtersOnlyTheBench(
      final boolean bench, final boolean enabled, final boolean vanilla, final boolean expected) {
    final RegistryKey<PointOfInterestType> key =
        bench
            ? Locksmiths.JOB_SITE
            : RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, Identifier.ofVanilla("armorer"));
    final Predicate<RegistryEntry<PointOfInterestType>> seeking =
        LocksmithJobs.seeking(entry -> vanilla, () -> enabled);

    assertEquals(expected, seeking.test(site(key)));
  }
}
