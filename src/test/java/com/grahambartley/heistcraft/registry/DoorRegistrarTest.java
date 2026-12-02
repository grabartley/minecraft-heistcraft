package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.AutomaticDoorBlock;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.BookshelfDoorBlock;
import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.block.CurtainDoorBlock;
import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.block.DutchDoorBlock;
import com.grahambartley.heistcraft.block.DyedDoorBlock;
import com.grahambartley.heistcraft.block.PetDoorBlock;
import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.RollerShutterDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.block.VaultDoorBlock;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.item.BaseDoorItem;
import com.grahambartley.heistcraft.item.DyedDoorItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorRegistrarTest {

  private RecordingDoorRegistrations registrations;
  private DoorRegistrar registrar;

  @BeforeEach
  void setUp() {
    registrations = new RecordingDoorRegistrations();
    registrar = new DoorRegistrar(registrations);
  }

  private static DoorDefinition named(final String name) {
    return DoorDefinition.of(name, BlockSetType.OAK, AbstractBlock.Settings::create);
  }

  @Test
  @DisplayName("one definition registers a block and an item under the same identifier")
  void registersBlockAndItemTogether() {
    final RegisteredDoor door = registrar.register(named("oak_door"));
    final Identifier id = Identifier.of("heistcraft", "oak_door");

    assertSame(door.block(), registrations.blocks().get(id));
    assertSame(door.item(), registrations.items().get(id));
  }

  @Test
  @DisplayName("the registered item places the door block registered beside it")
  void itemPlacesItsOwnBlock() {
    final RegisteredDoor door = registrar.register(named("oak_door"));

    assertSame(door.block(), door.item().getBlock());
  }

  @Test
  @DisplayName("the block is built from the style's own block set type and pipeline")
  void blockCarriesTheStyleItWasDefinedWith() {
    final DoorInteractionPipeline locked = DoorInteractionPipeline.of(context -> ActionResult.FAIL);
    final DoorDefinition definition =
        DoorDefinition.of("iron_door", BlockSetType.IRON, AbstractBlock.Settings::create)
            .with(locked);

    final RegisteredDoor door = registrar.register(definition);

    assertSame(BlockSetType.IRON, door.block().getBlockSetType());
    assertSame(locked, ((BaseDoorBlock) door.block()).getInteractionPipeline());
  }

  private static Stream<Arguments> kinds() {
    return Stream.of(
        Arguments.of(DoorKind.MULTI_BLOCK, AnimatedLeafDoorBlock.class),
        Arguments.of(DoorKind.BOOKSHELF, BookshelfDoorBlock.class),
        Arguments.of(DoorKind.CAMOUFLAGE, CamouflageDoorBlock.class),
        Arguments.of(DoorKind.DYED, DyedDoorBlock.class),
        Arguments.of(DoorKind.DUTCH, DutchDoorBlock.class),
        Arguments.of(DoorKind.PET, PetDoorBlock.class),
        Arguments.of(DoorKind.SLIDING, SlidingDoorBlock.class),
        Arguments.of(DoorKind.PORTCULLIS, PortcullisDoorBlock.class),
        Arguments.of(DoorKind.ROLLER_SHUTTER, RollerShutterDoorBlock.class),
        Arguments.of(DoorKind.CURTAIN, CurtainDoorBlock.class),
        Arguments.of(DoorKind.AUTOMATIC, AutomaticDoorBlock.class),
        Arguments.of(DoorKind.VAULT, VaultDoorBlock.class),
        Arguments.of(DoorKind.DRAWBRIDGE, DrawbridgeDoorBlock.class),
        Arguments.of(DoorKind.SALOON, SaloonDoorBlock.class));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("kinds")
  @DisplayName("each kind of door is built as the block that knows how that kind moves")
  void eachKindBuildsItsOwnBlock(final DoorKind kind, final Class<?> expected) {
    final RegisteredDoor door = registrar.register(named("oak_door").with(kind));

    assertSame(expected, door.block().getClass());
  }

  @Test
  @DisplayName("each door is built from its own settings instance rather than a shared one")
  void asksForFreshSettingsPerDoor() {
    final List<AbstractBlock.Settings> supplied = new ArrayList<>();
    final Supplier<AbstractBlock.Settings> settings =
        () -> {
          final AbstractBlock.Settings created = AbstractBlock.Settings.create();
          supplied.add(created);
          return created;
        };

    registrar.register(
        new DoorDefinition(
            "oak_door",
            BlockSetType.OAK,
            settings,
            DoorInteractionPipeline.STANDARD,
            DoorTransparency.CUTOUT,
            DoorKind.MULTI_BLOCK,
            Optional.empty()));
    registrar.register(
        new DoorDefinition(
            "spruce_door",
            BlockSetType.SPRUCE,
            settings,
            DoorInteractionPipeline.STANDARD,
            DoorTransparency.CUTOUT,
            DoorKind.MULTI_BLOCK,
            Optional.empty()));

    assertEquals(2, supplied.size());
    assertNotSame(supplied.get(0), supplied.get(1));
  }

  @Test
  @DisplayName("registering the same name twice fails loudly instead of shadowing the first door")
  void rejectsDuplicateNames() {
    registrar.register(named("oak_door"));

    assertThrows(IllegalArgumentException.class, () -> registrar.register(named("oak_door")));
  }

  @Test
  @DisplayName("a rejected duplicate leaves the registry exactly as it was")
  void rejectedDuplicateRegistersNothing() {
    registrar.register(named("oak_door"));

    assertThrows(IllegalArgumentException.class, () -> registrar.register(named("oak_door")));

    assertEquals(1, registrations.blocks().size());
    assertEquals(1, registrations.items().size());
    assertEquals(1, registrar.registered().size());
  }

  @Test
  @DisplayName("registering a list keeps the order the styles were declared in")
  void registerAllKeepsDeclarationOrder() {
    final List<RegisteredDoor> doors =
        registrar.registerAll(List.of(named("oak_door"), named("spruce_door"), named("iron_door")));

    assertEquals(
        List.of("oak_door", "spruce_door", "iron_door"),
        doors.stream().map(RegisteredDoor::name).toList());
    assertEquals(doors, registrar.registered());
  }

  @Test
  @DisplayName("an empty definition list registers nothing at all")
  void registerAllHandlesNoStyles() {
    assertTrue(registrar.registerAll(List.of()).isEmpty());
    assertTrue(registrations.blocks().isEmpty());
    assertTrue(registrar.registered().isEmpty());
  }

  @Test
  @DisplayName("callers cannot reach in and edit the list of registered doors")
  void registeredListIsACopy() {
    registrar.register(named("oak_door"));
    final List<RegisteredDoor> registered = registrar.registered();

    registrar.register(named("spruce_door"));

    assertEquals(1, registered.size());
    assertEquals(2, registrar.registered().size());
  }

  @Test
  @DisplayName("a registrar with nowhere to register is refused at construction")
  void refusesToBuildWithoutRegistrations() {
    assertThrows(IllegalArgumentException.class, () -> new DoorRegistrar(null));
  }

  @Test
  @DisplayName("a dyed door gets the item that carries and shows its colour")
  void aDyedDoorGetsTheDyedItem() {
    assertSame(
        DyedDoorItem.class,
        registrar.register(named("oak_door").with(DoorKind.DYED)).item().getClass());
    assertSame(
        BaseDoorItem.class,
        registrar.register(named("birch_door").with(DoorKind.DUTCH)).item().getClass());
  }
}
