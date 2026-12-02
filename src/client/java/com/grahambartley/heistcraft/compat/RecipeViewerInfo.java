package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public record RecipeViewerInfo(String name, Item item, List<Text> lines) {

  public static final String KEY_PREFIX = "heistcraft.info.door.";
  public static final String SIZING_KEY = KEY_PREFIX + "sizing";
  public static final String SPLITTING_KEY = KEY_PREFIX + "splitting";
  public static final String SWING_KEY = KEY_PREFIX + "swing";
  public static final String ONE_ITEM_KEY = KEY_PREFIX + "one_item";
  public static final String OPENS_BY_HAND_KEY = KEY_PREFIX + "opens_by_hand";
  public static final String REDSTONE_ONLY_KEY = KEY_PREFIX + "redstone_only";
  public static final String SHORT_LEAF_KEY = KEY_PREFIX + "short_leaf";
  public static final String BOTH_WAYS_KEY = KEY_PREFIX + "both_ways";
  public static final String RETURNS_TO_REST_KEY = KEY_PREFIX + "returns_to_rest";
  public static final String SLIDES_KEY = KEY_PREFIX + "slides";
  public static final String NEEDS_WALL_KEY = KEY_PREFIX + "needs_wall";
  public static final String RISES_KEY = KEY_PREFIX + "rises";
  public static final String PARTS_KEY = KEY_PREFIX + "parts";
  public static final String OPENS_ITSELF_KEY = KEY_PREFIX + "opens_itself";
  public static final String HEAVY_SWING_KEY = KEY_PREFIX + "heavy_swing";
  public static final String LOWERS_KEY = KEY_PREFIX + "lowers";
  public static final String FLUSH_KEY = KEY_PREFIX + "flush";
  public static final String CAMOUFLAGE_KEY = KEY_PREFIX + "camouflage";
  public static final String DYED_KEY = KEY_PREFIX + "dyed";
  public static final String DUTCH_HALVES_KEY = KEY_PREFIX + "dutch_halves";
  public static final String PET_FLAP_KEY = KEY_PREFIX + "pet_flap";
  public static final String OPENS_BY_HAND_NOT_VILLAGERS_KEY =
      KEY_PREFIX + "opens_by_hand_not_villagers";

  private static final Map<String, String> STYLE_KEYS =
      Map.of(
          "sculk_door", KEY_PREFIX + "silent",
          "amethyst_door", KEY_PREFIX + "chimes",
          "saloon_door", KEY_PREFIX + "no_lock");

  private static final List<String> MULTI_BLOCK_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY);
  private static final List<String> BOOKSHELF_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, FLUSH_KEY);
  private static final List<String> CAMOUFLAGE_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, CAMOUFLAGE_KEY);
  private static final List<String> DYED_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, DYED_KEY);
  private static final List<String> DUTCH_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, DUTCH_HALVES_KEY);
  private static final List<String> PET_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, PET_FLAP_KEY);
  private static final List<String> SALOON_LINES =
      List.of(SHORT_LEAF_KEY, BOTH_WAYS_KEY, RETURNS_TO_REST_KEY);
  private static final List<String> SLIDING_LINES = List.of(SIZING_KEY, SLIDES_KEY, NEEDS_WALL_KEY);
  private static final List<String> RISING_LINES = List.of(SIZING_KEY, RISES_KEY);
  private static final List<String> CURTAIN_LINES = List.of(SIZING_KEY, PARTS_KEY, DYED_KEY);
  private static final List<String> AUTOMATIC_LINES = List.of(SIZING_KEY, PARTS_KEY);
  private static final List<String> DRAWBRIDGE_LINES = List.of(SIZING_KEY, LOWERS_KEY);
  private static final List<String> VAULT_LINES =
      List.of(SIZING_KEY, SPLITTING_KEY, SWING_KEY, HEAVY_SWING_KEY);
  private static final String ID_RECIPE_NAME = "info";

  public RecipeViewerInfo {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("A recipe viewer entry needs the name of what it covers");
    }
    if (item == null) {
      throw new IllegalArgumentException("A recipe viewer entry for " + name + " needs an item");
    }
    if (lines == null || lines.isEmpty()) {
      throw new IllegalArgumentException("A recipe viewer entry for " + name + " says nothing");
    }
    lines = List.copyOf(lines);
  }

  public static List<RecipeViewerInfo> forDoors(final List<RegisteredDoor> doors) {
    return doors.stream().map(RecipeViewerInfo::forDoor).toList();
  }

  public static RecipeViewerInfo forDoor(final RegisteredDoor door) {
    final List<Text> lines =
        new ArrayList<>(shapeLinesFor(door).stream().map(Text::translatable).toList());
    lines.add(Text.translatable(openingKeyFor(door)));
    styleKeyFor(door).map(Text::translatable).ifPresent(lines::add);
    if (door.definition().kind() != DoorKind.SALOON) {
      lines.add(Text.translatable(ONE_ITEM_KEY));
    }
    return new RecipeViewerInfo(door.name(), door.item(), lines);
  }

  public static List<String> shapeLinesFor(final RegisteredDoor door) {
    return switch (door.definition().kind()) {
      case MULTI_BLOCK -> MULTI_BLOCK_LINES;
      case BOOKSHELF -> BOOKSHELF_LINES;
      case CAMOUFLAGE -> CAMOUFLAGE_LINES;
      case DYED -> DYED_LINES;
      case DUTCH -> DUTCH_LINES;
      case PET -> PET_LINES;
      case SLIDING -> SLIDING_LINES;
      case PORTCULLIS, ROLLER_SHUTTER -> RISING_LINES;
      case CURTAIN -> CURTAIN_LINES;
      case AUTOMATIC -> AUTOMATIC_LINES;
      case VAULT -> VAULT_LINES;
      case DRAWBRIDGE -> DRAWBRIDGE_LINES;
      case SALOON -> SALOON_LINES;
    };
  }

  public static Optional<String> styleKeyFor(final RegisteredDoor door) {
    return Optional.ofNullable(STYLE_KEYS.get(door.definition().name()));
  }

  public static String openingKeyFor(final RegisteredDoor door) {
    if (door.definition().kind() == DoorKind.AUTOMATIC) {
      return OPENS_ITSELF_KEY;
    }
    if (!door.block().getBlockSetType().canOpenByHand()) {
      return REDSTONE_ONLY_KEY;
    }
    return door.definition().kind().villagersLeaveIt()
        ? OPENS_BY_HAND_NOT_VILLAGERS_KEY
        : OPENS_BY_HAND_KEY;
  }

  public Identifier id() {
    return SyntheticRecipeIds.of(ID_RECIPE_NAME, name);
  }
}
