package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorDefinition;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class SwingHiddenModelsTest {

  private static final Identifier GLASS_DOOR = Identifier.of("more-doors", "glass_door");

  private final BakedModel model = mock(BakedModel.class);
  private final SwingHiddenModels plugin = new SwingHiddenModels(List.of(door()), pos -> false);

  private static RegisteredDoor door() {
    final DoorDefinition definition = mock(DoorDefinition.class);
    when(definition.id()).thenReturn(GLASS_DOOR);
    final RegisteredDoor door = mock(RegisteredDoor.class);
    when(door.definition()).thenReturn(definition);
    return door;
  }

  @Test
  @DisplayName("every placed model of a door can be hidden while that cell swings")
  void wrapsEveryPlacedDoorModel() {
    final BakedModel wrapped =
        plugin.hideable(model, new ModelIdentifier(GLASS_DOOR, "facing=north,open=true"));

    assertInstanceOf(SwingHiddenModel.class, wrapped);
    assertSame(model, SwingHiddenModel.unwrapped(wrapped));
  }

  @Test
  @DisplayName("item models, other blocks and missing models are left as they are")
  void leavesEverythingElseAlone() {
    assertSame(model, plugin.hideable(model, new ModelIdentifier(GLASS_DOOR, "inventory")));
    assertSame(
        model,
        plugin.hideable(
            model, new ModelIdentifier(Identifier.of("minecraft", "oak_door"), "open=true")));
    assertSame(model, plugin.hideable(model, null));
    assertNull(plugin.hideable(null, new ModelIdentifier(GLASS_DOOR, "open=true")));
  }
}
