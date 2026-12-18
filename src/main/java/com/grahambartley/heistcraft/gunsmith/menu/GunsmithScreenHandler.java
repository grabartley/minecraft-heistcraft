package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.RoundKind;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadMode;
import com.grahambartley.heistcraft.menu.ModScreenHandlers;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.shared.guns.data.GunData;
import com.grahambartley.shared.guns.data.GunDefinitions;
import com.grahambartley.shared.guns.item.GunItem;
import com.grahambartley.shared.guns.item.MagazineItem;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class GunsmithScreenHandler extends ScreenHandler {

  public static final int ASSEMBLE_RESULT = 0;
  public static final int GRID_START = 1;
  public static final int LOAD_RESULT = GRID_START + GunsmithingInput.GRID_SIZE;
  public static final int LOAD_START = LOAD_RESULT + 1;
  public static final int MAGAZINE = LOAD_START + GunsmithingInput.LOAD_SIZE;
  public static final int ROUNDS = MAGAZINE + 1;
  public static final int GUN = ROUNDS + 1;
  public static final int MODS_START = GUN + 1;
  public static final int INVENTORY_START = MODS_START + 7;
  public static final int HOTBAR_START = INVENTORY_START + 27;
  public static final int SLOTS_END = HOTBAR_START + 9;
  public static final int MODE_BUTTON = 3;
  public static final int PICK_BUTTON = 10;

  private static final int TAB_PROPERTY = 0;
  private static final int MODE_PROPERTY = 1;
  private static final int PICK_PROPERTY = 2;
  private static final float WORK_VOLUME = 0.8f;
  private static final float WORK_PITCH = 1.0f;

  private final ScreenHandlerContext context;
  private final PlayerEntity player;
  private final World world;
  private final PropertyDelegate properties;
  private final SimpleInventory grid = new SimpleInventory(GunsmithingInput.GRID_SIZE);
  private final CraftingResultInventory assembleResult = new CraftingResultInventory();
  private final SimpleInventory loadInputs = new SimpleInventory(GunsmithingInput.LOAD_SIZE);
  private final CraftingResultInventory loadResult = new CraftingResultInventory();
  private final SimpleInventory magazine = new SimpleInventory(1);
  private final SimpleInventory rounds = new SimpleInventory(1);
  private final SimpleInventory gun = new SimpleInventory(1);
  private final GunModInventory mods;
  private List<RecipeEntry<GunsmithingRecipe>> matches = List.of();
  private boolean filling;

  public GunsmithScreenHandler(final int syncId, final PlayerInventory inventory) {
    this(syncId, inventory, ScreenHandlerContext.EMPTY);
  }

  public GunsmithScreenHandler(
      final int syncId, final PlayerInventory inventory, final ScreenHandlerContext context) {
    this(
        syncId,
        inventory,
        context,
        () -> GunDefinitions.of(inventory.player.getWorld()),
        new ArrayPropertyDelegate(3));
  }

  public GunsmithScreenHandler(
      final int syncId,
      final PlayerInventory inventory,
      final ScreenHandlerContext context,
      final Supplier<GunData> data,
      final PropertyDelegate properties) {
    super(ModScreenHandlers.GUNSMITH, syncId);
    this.context = context;
    this.player = inventory.player;
    this.world = inventory.player.getWorld();
    this.properties = properties;
    this.mods = new GunModInventory(gun, data);
    final Supplier<GunsmithTab> showing = this::tab;
    addSlot(
        new BenchResultSlot(
            assembleResult,
            GunsmithLayout.ASSEMBLE_RESULT,
            GunsmithTab.ASSEMBLE,
            showing,
            player,
            this::takeAssembled));
    for (int index = 0; index < GunsmithingInput.GRID_SIZE; index++) {
      addSlot(
          new TabSlot(
              grid,
              index,
              new GunsmithLayout.Point(
                  GunsmithLayout.GRID.x() + index % 3 * GunsmithLayout.SLOT,
                  GunsmithLayout.GRID.y() + index / 3 * GunsmithLayout.SLOT),
              GunsmithTab.ASSEMBLE,
              showing,
              stack -> true));
    }
    addSlot(
        new BenchResultSlot(
            loadResult,
            GunsmithLayout.LOAD_RESULT,
            GunsmithTab.LOAD,
            showing,
            player,
            this::takeLoaded));
    final List<GunsmithLayout.Point> loadSlots =
        List.of(
            GunsmithLayout.CASING,
            GunsmithLayout.POWDER,
            GunsmithLayout.BULLET,
            GunsmithLayout.MODIFIER);
    for (int index = 0; index < GunsmithingInput.LOAD_SIZE; index++) {
      addSlot(
          new TabSlot(
              loadInputs, index, loadSlots.get(index), GunsmithTab.LOAD, showing, stack -> true));
    }
    addSlot(
        new TabSlot(
            magazine,
            0,
            GunsmithLayout.MAGAZINE,
            GunsmithTab.LOAD,
            showing,
            stack -> stack.getItem() instanceof MagazineItem));
    addSlot(
        new TabSlot(
            rounds,
            0,
            GunsmithLayout.ROUNDS,
            GunsmithTab.LOAD,
            showing,
            GunsmithScreenHandler::round));
    addSlot(
        new TabSlot(
            gun,
            0,
            GunsmithLayout.GUN,
            GunsmithTab.MODIFY,
            showing,
            stack -> stack.getItem() instanceof GunItem) {
          @Override
          public int getMaxItemCount() {
            return 1;
          }
        });
    for (int index = 0; index < mods.size(); index++) {
      addSlot(
          new ModSlot(
              mods, index, GunsmithLayout.MOD_SLOTS.get(GunModInventory.slotName(index)), showing));
    }
    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 9; column++) {
        addSlot(
            new Slot(
                inventory,
                column + row * 9 + 9,
                GunsmithLayout.INVENTORY_X + column * GunsmithLayout.SLOT,
                GunsmithLayout.INVENTORY_Y + row * GunsmithLayout.SLOT));
      }
    }
    for (int column = 0; column < 9; column++) {
      addSlot(
          new Slot(
              inventory,
              column,
              GunsmithLayout.INVENTORY_X + column * GunsmithLayout.SLOT,
              GunsmithLayout.HOTBAR_Y));
    }
    addProperties(properties);
    grid.addListener(sender -> onContentChanged(sender));
    loadInputs.addListener(sender -> onContentChanged(sender));
    magazine.addListener(sender -> onContentChanged(sender));
    rounds.addListener(sender -> onContentChanged(sender));
  }

  public static boolean round(final ItemStack stack) {
    for (final RoundKind kind : RoundKind.values()) {
      if (stack.isIn(kind.tag())) {
        return true;
      }
    }
    return false;
  }

  public GunsmithTab tab() {
    return GunsmithTab.byIndex(properties.get(TAB_PROPERTY));
  }

  public LoadMode mode() {
    return LoadMode.byIndex(properties.get(MODE_PROPERTY));
  }

  public int picked() {
    return properties.get(PICK_PROPERTY);
  }

  public List<RecipeEntry<GunsmithingRecipe>> matches() {
    return matches;
  }

  public GunModInventory mods() {
    return mods;
  }

  public ItemStack gunStack() {
    return gun.getStack(0);
  }

  @Override
  public boolean onButtonClick(final PlayerEntity clicker, final int id) {
    if (id >= 0 && id < GunsmithTab.values().length) {
      properties.set(TAB_PROPERTY, id);
      return true;
    }
    if (id == MODE_BUTTON) {
      properties.set(MODE_PROPERTY, mode().toggled().ordinal());
      updateLoad();
      return true;
    }
    final int pick = id - PICK_BUTTON;
    if (pick >= 0 && pick < matches.size()) {
      properties.set(PICK_PROPERTY, pick);
      updateAssembled();
      return true;
    }
    return false;
  }

  @Override
  public void onContentChanged(final Inventory changed) {
    if (changed == grid) {
      final List<RecipeEntry<GunsmithingRecipe>> found =
          BenchRecipes.assembled(world, assembleInput());
      if (!found.stream()
          .map(RecipeEntry::id)
          .toList()
          .equals(matches.stream().map(RecipeEntry::id).toList())) {
        properties.set(PICK_PROPERTY, 0);
      }
      matches = found;
      updateAssembled();
    } else if (changed == loadInputs) {
      updateLoad();
    } else if (changed == magazine || changed == rounds) {
      fillMagazine();
    }
    super.onContentChanged(changed);
  }

  private GunsmithingInput assembleInput() {
    return GunsmithingInput.assemble(grid.getHeldStacks());
  }

  private GunsmithingInput loadInput() {
    return GunsmithingInput.load(loadInputs.getHeldStacks(), mode());
  }

  private void updateAssembled() {
    if (world.isClient()) {
      return;
    }
    final ItemStack made =
        picked() < matches.size()
            ? matches.get(picked()).value().craft(assembleInput(), world.getRegistryManager())
            : ItemStack.EMPTY;
    assembleResult.setStack(0, made);
    assembleResult.setLastRecipe(picked() < matches.size() ? matches.get(picked()) : null);
  }

  private void updateLoad() {
    if (world.isClient()) {
      return;
    }
    final Optional<BenchRecipes.Load> found = BenchRecipes.loaded(world, loadInput());
    loadResult.setStack(0, found.map(load -> load.batch().output()).orElse(ItemStack.EMPTY));
    loadResult.setLastRecipe(found.map(BenchRecipes.Load::recipe).orElse(null));
  }

  private void fillMagazine() {
    if (world.isClient() || filling) {
      return;
    }
    filling = true;
    final ItemStack held = rounds.getStack(0);
    final int added = MagazineItem.fill(magazine.getStack(0), held, held.getCount());
    if (added > 0) {
      held.decrement(added);
      rounds.markDirty();
      magazine.markDirty();
    }
    filling = false;
  }

  private void takeAssembled(final PlayerEntity taker, final ItemStack made) {
    final GunsmithingInput input = assembleInput();
    final DefaultedList<ItemStack> left =
        picked() < matches.size()
            ? matches.get(picked()).value().getRemainder(input)
            : DefaultedList.ofSize(input.getSize(), ItemStack.EMPTY);
    for (int index = 0; index < GunsmithingInput.GRID_SIZE; index++) {
      if (!grid.getStack(index).isEmpty()) {
        grid.removeStack(index, 1);
      }
      giveBack(taker, grid, index, left.get(index));
    }
    work();
    onContentChanged(grid);
  }

  private void takeLoaded(final PlayerEntity taker, final ItemStack made) {
    final Optional<BenchRecipes.Load> found = BenchRecipes.loaded(world, loadInput());
    if (found.isEmpty()) {
      return;
    }
    final List<Integer> taken = found.get().batch().taken();
    for (int index = 0; index < GunsmithingInput.LOAD_SIZE; index++) {
      final ItemStack used = loadInputs.getStack(index);
      final int count = taken.get(index);
      if (count <= 0 || used.isEmpty()) {
        continue;
      }
      final ItemStack remainder =
          used.getItem().hasRecipeRemainder()
              ? new ItemStack(used.getItem().getRecipeRemainder(), count)
              : ItemStack.EMPTY;
      loadInputs.removeStack(index, count);
      giveBack(taker, loadInputs, index, remainder);
    }
    work();
    onContentChanged(loadInputs);
  }

  private static void giveBack(
      final PlayerEntity taker, final Inventory into, final int index, final ItemStack remainder) {
    if (remainder.isEmpty()) {
      return;
    }
    final ItemStack there = into.getStack(index);
    if (there.isEmpty()) {
      into.setStack(index, remainder);
    } else if (ItemStack.areItemsAndComponentsEqual(there, remainder)
        && there.getCount() + remainder.getCount() <= there.getMaxCount()) {
      there.increment(remainder.getCount());
    } else if (!taker.getInventory().insertStack(remainder)) {
      taker.dropItem(remainder, false);
    }
  }

  private void work() {
    context.run(
        (at, pos) ->
            SoundPlayer.shared()
                .atBlock(
                    at,
                    pos,
                    SoundCue.block(SoundEvents.BLOCK_SMITHING_TABLE_USE, WORK_VOLUME, WORK_PITCH)));
  }

  @Override
  public ItemStack quickMove(final PlayerEntity mover, final int index) {
    final Slot slot = slots.get(index);
    if (!slot.hasStack()) {
      return ItemStack.EMPTY;
    }
    final ItemStack moving = slot.getStack();
    final ItemStack before = moving.copy();
    if (index == ASSEMBLE_RESULT || index == LOAD_RESULT) {
      moving.getItem().onCraftByPlayer(moving, mover.getWorld(), mover);
      if (!insertItem(moving, INVENTORY_START, SLOTS_END, true)) {
        return ItemStack.EMPTY;
      }
      slot.onQuickTransfer(moving, before);
    } else if (index < INVENTORY_START) {
      if (index >= MODS_START) {
        final ItemStack removed = slot.takeStack(1);
        if (!insertItem(removed, INVENTORY_START, SLOTS_END, false)) {
          slot.setStack(removed);
          return ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
      }
      if (!insertItem(moving, INVENTORY_START, SLOTS_END, false)) {
        return ItemStack.EMPTY;
      }
    } else if (!moveIntoBench(moving)) {
      return ItemStack.EMPTY;
    }
    if (moving.isEmpty()) {
      slot.setStack(ItemStack.EMPTY);
    } else {
      slot.markDirty();
    }
    if (moving.getCount() == before.getCount()) {
      return ItemStack.EMPTY;
    }
    slot.onTakeItem(mover, moving);
    return before;
  }

  private boolean moveIntoBench(final ItemStack moving) {
    return switch (tab()) {
      case ASSEMBLE -> insertItem(moving, GRID_START, LOAD_RESULT, false);
      case LOAD -> moveIntoLoad(moving);
      case MODIFY -> moveIntoModify(moving);
    };
  }

  private boolean moveIntoLoad(final ItemStack moving) {
    if (moving.getItem() instanceof MagazineItem) {
      return insertItem(moving, MAGAZINE, MAGAZINE + 1, false);
    }
    if (round(moving) && !magazine.getStack(0).isEmpty()) {
      return insertItem(moving, ROUNDS, ROUNDS + 1, false);
    }
    return BenchRecipes.loadSlotFor(world, moving)
        .map(slot -> insertItem(moving, LOAD_START + slot, LOAD_START + slot + 1, false))
        .orElse(false);
  }

  private boolean moveIntoModify(final ItemStack moving) {
    if (moving.getItem() instanceof GunItem) {
      return insertItem(moving, GUN, GUN + 1, false);
    }
    final Optional<Integer> slot = mods.slotFor(moving);
    if (slot.isEmpty() || !mods.getStack(slot.get()).isEmpty()) {
      return false;
    }
    mods.setStack(slot.get(), moving.copyWithCount(1));
    moving.decrement(1);
    return true;
  }

  @Override
  public boolean canInsertIntoSlot(final ItemStack stack, final Slot slot) {
    return !(slot instanceof BenchResultSlot)
        && !(slot instanceof ModSlot)
        && super.canInsertIntoSlot(stack, slot);
  }

  @Override
  public boolean canUse(final PlayerEntity user) {
    return canUse(context, user, Gunsmithing.bench());
  }

  @Override
  public void onClosed(final PlayerEntity closer) {
    super.onClosed(closer);
    context.run(
        (at, pos) -> {
          for (final Inventory held : List.of(grid, loadInputs, magazine, rounds, gun)) {
            dropInventory(closer, held);
          }
        });
  }
}
