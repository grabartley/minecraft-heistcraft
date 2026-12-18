package com.grahambartley.heistcraft.client.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewState;
import com.grahambartley.heistcraft.network.CrewSyncPayload;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MaskedNamesTest {

  private static final Item MASK = mock(Item.class);

  private final PlayerEntity viewer = mock(PlayerEntity.class);

  @AfterEach
  void leaveCrew() {
    CrewClient.receive(CrewSyncPayload.NO_CREW);
  }

  @ParameterizedTest
  @CsvSource({
    "true,false,false,true",
    "true,true,false,false",
    "true,false,true,false",
    "true,true,true,false",
    "false,false,false,false",
    "false,true,false,false",
    "false,false,true,false"
  })
  @DisplayName("a masked player's name is hidden only from players outside their crew")
  void hidesOnlyFromStrangers(
      final boolean masked, final boolean self, final boolean mate, final boolean hidden) {
    assertEquals(hidden, MaskedNames.hides(masked, self, mate));
  }

  @Test
  @DisplayName("a stranger in a mask has no name tag")
  void maskedStrangerHidden() {
    assertEquals(false, MaskedNames.shows(player(MASK), viewer, MASK));
  }

  @Test
  @DisplayName("a crewmate in a mask keeps their name tag")
  void maskedMateShown() {
    final PlayerEntity mate = player(MASK);
    CrewClient.receive(
        new CrewSyncPayload(List.of(new CrewMate(mate.getUuid(), "Mate", CrewState.FINE))));
    assertEquals(true, MaskedNames.shows(mate, viewer, MASK));
  }

  @Test
  @DisplayName("the viewer's own mask hides nothing from themselves")
  void ownMaskShown() {
    final PlayerEntity self = player(MASK);
    assertEquals(true, MaskedNames.shows(self, self, MASK));
  }

  @Test
  @DisplayName("a stranger in another helmet keeps their name tag")
  void otherHelmetShown() {
    assertEquals(true, MaskedNames.shows(player(mock(Item.class)), viewer, MASK));
  }

  @Test
  @DisplayName("a stranger with nothing on their head keeps their name tag")
  void bareHeadShown() {
    assertEquals(true, MaskedNames.shows(player(null), viewer, MASK));
  }

  @Test
  @DisplayName("a name tag the game already hides stays hidden without looking at the mask")
  void hiddenStaysHidden() {
    assertEquals(false, MaskedNames.shows(player(MASK), false, viewer));
  }

  @Test
  @DisplayName("a mob's name tag is left alone")
  void mobUnchanged() {
    final LivingEntity mob = mock(LivingEntity.class);
    assertEquals(true, MaskedNames.shows(mob, viewer, MASK));
  }

  private static PlayerEntity player(final Item worn) {
    final ItemStack helmet = mock(ItemStack.class);
    when(helmet.isOf(any())).thenAnswer(call -> call.getArgument(0) == worn && worn != null);
    final PlayerEntity player = mock(PlayerEntity.class);
    when(player.getUuid()).thenReturn(UUID.randomUUID());
    when(player.getEquippedStack(EquipmentSlot.HEAD)).thenReturn(helmet);
    return player;
  }
}
