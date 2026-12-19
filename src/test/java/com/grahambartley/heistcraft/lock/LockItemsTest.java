package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockItemsTest {

  private static final Path MODELS = Path.of("src/main/resources/assets/heistcraft/models");
  private static final Path FITTED = MODELS.resolve("block/mechanism");
  private static final Path ITEMS = MODELS.resolve("item");
  private static final double DOOR_FACE = 8.0;

  private RecordingLockRegistrations registrations;

  @BeforeEach
  void registerAfresh() {
    registrations = new RecordingLockRegistrations();
    LockItems.register(registrations);
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("every metal registers a lock and a key under its own name")
  void registersALockAndKeyPerMetal(final LockMetal metal) {
    final Map<Identifier, Item> registered = registrations.items();

    assertSame(
        LockItems.lock(metal), registered.get(Identifier.of(HeistCraft.MOD_ID, metal.lockName())));
    assertSame(
        LockItems.key(metal), registered.get(Identifier.of(HeistCraft.MOD_ID, metal.keyName())));
  }

  @Test
  @DisplayName("the keyring is registered once")
  void registersTheKeyring() {
    assertSame(
        LockItems.keyring(),
        registrations.items().get(Identifier.of(HeistCraft.MOD_ID, LockItems.KEYRING_NAME)));
  }

  @Test
  @DisplayName("the lockpick is registered once")
  void registersTheLockpick() {
    assertSame(
        LockItems.lockpick(),
        registrations.items().get(Identifier.of(HeistCraft.MOD_ID, LockItems.LOCKPICK_NAME)));
  }

  @Test
  @DisplayName("registration covers a lock and key per metal, the keyring, the pick, and no more")
  void registersExactlyTheLockSystem() {
    assertEquals(LockMetal.values().length * 2 + 5, registrations.items().size());
    assertEquals(registrations.items().size(), LockItems.all().size());
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a lock carries its own metal and a key carries its own metal")
  void carriesItsMetal(final LockMetal metal) {
    assertEquals(metal, LockItems.lock(metal).metal());
    assertEquals(metal, LockItems.key(metal).metal());
  }

  @Test
  @DisplayName("a lock never stacks, so two locks never share an identity")
  void keepsLocksUnstackable() {
    assertEquals(LockItems.LOCK_STACK_SIZE, LockItems.lock(LockMetal.IRON).getMaxCount());
    assertEquals(LockItems.KEYRING_STACK_SIZE, LockItems.keyring().getMaxCount());
  }

  @Test
  @DisplayName("the catalogue lists every key and ends with the keyring then the picks")
  void listsTheCatalogueInOrder() {
    assertEquals(LockMetal.values().length, LockItems.keys().size());
    final List<Item> all = LockItems.all();
    assertEquals(
        List.of(LockItems.lockpick(), LockItems.steelPick(), LockItems.masterPick()),
        all.subList(all.size() - 3, all.size()));
    assertInstanceOf(KeyringItem.class, all.get(all.size() - 4));
    assertTrue(LockItems.all().containsAll(LockItems.keys()));
  }

  @Test
  @DisplayName("a lockpick stacks to 16 and carries its own wear, not vanilla damage")
  void lockpicksStack() {
    assertEquals(LockpickItem.MAX_STACK, LockItems.lockpick().getMaxCount());
    assertEquals(16, LockpickItem.MAX_STACK);
    assertFalse(LockItems.lockpick().getComponents().contains(DataComponentTypes.MAX_DAMAGE));
    assertEquals(LockpickItem.PICKS_BEFORE_IT_SNAPS, LockItems.lockpick().durability());
  }

  @ParameterizedTest
  @CsvSource({"lockpick,COPPER,24", "steel_pick,IRON,16", "master_pick,DIAMOND,10"})
  @DisplayName("each pick registers under its name with its rating and durability")
  void registersEveryPick(final String name, final PickTier rating, final int durability) {
    final LockpickItem pick =
        (LockpickItem) registrations.items().get(Identifier.of(HeistCraft.MOD_ID, name));

    assertEquals(rating, pick.rating());
    assertEquals(durability, pick.durability());
    assertEquals(LockpickItem.MAX_STACK, pick.getMaxCount());
  }

  @Test
  @DisplayName("a catalogue needs somewhere to register its items")
  void refusesToRegisterNowhere() {
    assertThrows(IllegalArgumentException.class, () -> LockItems.register(null));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a held lock is the fitted padlock without its hasp, moved along z only")
  void aHeldLockIsTheFittedPadlock(final LockMetal metal) throws IOException {
    final List<JsonElement> fitted =
        elements(FITTED.resolve("lock_locked.json")).stream()
            .filter(e -> !e.getAsJsonObject().get("name").getAsString().startsWith("hasp"))
            .toList();
    final List<JsonElement> held = elements(ITEMS.resolve(metal.asString() + "_lock.json"));

    assertEquals(fitted.size(), held.size());
    final double shift = z(held.get(0), "from") - z(fitted.get(0), "from");
    for (int i = 0; i < fitted.size(); i++) {
      final JsonObject a = fitted.get(i).getAsJsonObject();
      final JsonObject b = held.get(i).getAsJsonObject();
      assertEquals(a.get("name"), b.get("name"));
      assertEquals(a.get("faces"), b.get("faces"), a.get("name").toString());
      for (final String corner : List.of("from", "to")) {
        final JsonArray p = a.getAsJsonArray(corner);
        final JsonArray q = b.getAsJsonArray(corner);
        assertEquals(p.get(0).getAsDouble(), q.get(0).getAsDouble(), 1e-3);
        assertEquals(p.get(1).getAsDouble(), q.get(1).getAsDouble(), 1e-3);
        assertEquals(p.get(2).getAsDouble() + shift, q.get(2).getAsDouble(), 1e-3);
      }
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"lock_unlocked", "lock_locked_alarmed", "lock_unlocked_alarmed"})
  @DisplayName("every fitted lock is the locked padlock apart from its shackle and alarm")
  void everyFittedLockSharesTheLockedBody(final String template) throws IOException {
    final List<JsonElement> locked = body(FITTED.resolve("lock_locked.json"));
    final List<JsonElement> other = body(FITTED.resolve(template + ".json"));

    assertEquals(locked, other);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"lock_locked", "lock_unlocked", "lock_locked_alarmed", "lock_unlocked_alarmed"})
  @DisplayName("no part of a fitted lock sits behind the face of the door")
  void noFittedPartSitsBehindTheDoor(final String template) throws IOException {
    for (final JsonElement element : elements(FITTED.resolve(template + ".json"))) {
      assertTrue(
          z(element, "from") >= DOOR_FACE,
          template + " " + element.getAsJsonObject().get("name") + " starts behind the door");
    }
  }

  private static List<JsonElement> body(final Path model) throws IOException {
    return elements(model).stream()
        .filter(
            e -> {
              final String name = e.getAsJsonObject().get("name").getAsString();
              return !name.startsWith("shackle") && !name.startsWith("alarm");
            })
        .toList();
  }

  private static List<JsonElement> elements(final Path model) throws IOException {
    return new Gson()
        .fromJson(Files.readString(model), JsonObject.class)
        .getAsJsonArray("elements")
        .asList();
  }

  private static double z(final JsonElement element, final String corner) {
    return element.getAsJsonObject().getAsJsonArray(corner).get(2).getAsDouble();
  }
}
