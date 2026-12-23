package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.BenchBatch;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.heistcraft.menu.ModScreenHandlers;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.shared.menus.api.ResultSlot;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public class GunsmithScreenHandler extends ScreenHandler {

  public static final int NO_PICK = -1;
  public static final int RESULT = 0;
  public static final int GRID_START = 1;
  public static final int INVENTORY_START = GRID_START + GunsmithingInput.GRID_SIZE;
  public static final int HOTBAR_START = INVENTORY_START + 27;
  public static final int SLOTS_END = HOTBAR_START + 9;

  private static final float WORK_VOLUME = 0.8f;
  private static final float WORK_PITCH = 1.0f;

  private final ScreenHandlerContext context;
  private final PlayerEntity player;
  private final World world;
  private final Property pick = addProperty(Property.create());
  private final SimpleInventory grid = new SimpleInventory(GunsmithingInput.GRID_SIZE);
  private final CraftingResultInventory result = new CraftingResultInventory();
  private List<RecipeEntry<GunsmithingRecipe>> matches = List.of();
  private List<BenchChoice> choices = List.of();
  private List<ItemStack> shown = List.of();

  public GunsmithScreenHandler(final int syncId, final PlayerInventory inventory) {
    this(syncId, inventory, ScreenHandlerContext.EMPTY);
  }

  public GunsmithScreenHandler(
      final int syncId, final PlayerInventory inventory, final ScreenHandlerContext context) {
    super(ModScreenHandlers.GUNSMITH, syncId);
    this.context = context;
    this.player = inventory.player;
    this.world = inventory.player.getWorld();
    addSlot(
        new ResultSlot(
            result,
            0,
            GunsmithLayout.RESULT.x(),
            GunsmithLayout.RESULT.y(),
            player,
            this::takeResult));
    addSlots(
        grid,
        0,
        GunsmithingInput.GRID_WIDTH,
        GunsmithingInput.GRID_SIZE,
        GunsmithLayout.GRID.x(),
        GunsmithLayout.GRID.y());
    addSlots(inventory, 9, 9, 27, GunsmithLayout.INVENTORY_X, GunsmithLayout.INVENTORY_Y);
    addSlots(inventory, 0, 9, 9, GunsmithLayout.INVENTORY_X, GunsmithLayout.HOTBAR_Y);
    grid.addListener(this::onContentChanged);
  }

  private void addSlots(
      final Inventory from,
      final int first,
      final int columns,
      final int count,
      final int left,
      final int top) {
    for (int index = 0; index < count; index++) {
      addSlot(
          new Slot(
              from,
              first + index,
              left + index % columns * GunsmithLayout.SLOT,
              top + index / columns * GunsmithLayout.SLOT));
    }
  }

  public List<ItemStack> choices() {
    return shown;
  }

  public int button(final int choice) {
    return choices.get(choice).button();
  }

  public int picked() {
    return matches.isEmpty() ? NO_PICK : pick.get();
  }

  @Override
  public boolean onButtonClick(final PlayerEntity clicker, final int id) {
    if (choices.stream().noneMatch(choice -> choice.button() == id)) {
      return false;
    }
    if (world.isClient()) {
      return true;
    }
    if (matches.isEmpty()) {
      return takeOff(clicker, id);
    }
    pick.set(id);
    showResult();
    return true;
  }

  private boolean takeOff(final PlayerEntity clicker, final int button) {
    final ItemStack removed =
        LoneGun.in(grid.getHeldStacks())
            .map(gun -> gun.takeOff(clicker, button))
            .orElse(ItemStack.EMPTY);
    if (removed.isEmpty()) {
      return false;
    }
    clicker.getInventory().offerOrDrop(removed);
    work();
    grid.markDirty();
    return true;
  }

  @Override
  public void onContentChanged(final Inventory changed) {
    final List<RecipeEntry<GunsmithingRecipe>> found = BenchRecipes.matching(world, input());
    if (!world.isClient()) {
      pick.set(BenchRecipes.keepPick(matches, pick.get(), found));
    }
    matches = found;
    choices =
        LoneGun.in(grid.getHeldStacks())
            .map(gun -> gun.mods(world))
            .filter(mods -> !mods.isEmpty())
            .orElseGet(this::matchesToPickFrom);
    shown = choices.stream().map(BenchChoice::shown).toList();
    showResult();
    super.onContentChanged(changed);
  }

  private List<BenchChoice> matchesToPickFrom() {
    if (matches.size() < 2) {
      return List.of();
    }
    final GunsmithingInput input = input();
    return IntStream.range(0, matches.size())
        .mapToObj(
            index ->
                new BenchChoice(
                    index, matches.get(index).value().craft(input, world.getRegistryManager())))
        .toList();
  }

  private GunsmithingInput input() {
    return new GunsmithingInput(grid.getHeldStacks());
  }

  private Optional<RecipeEntry<GunsmithingRecipe>> pickedRecipe() {
    final int index = picked();
    return index >= 0 && index < matches.size()
        ? Optional.of(matches.get(index))
        : Optional.empty();
  }

  private void showResult() {
    if (world.isClient()) {
      return;
    }
    result.setStack(
        0,
        pickedRecipe()
            .map(entry -> entry.value().craft(input(), world.getRegistryManager()))
            .orElse(ItemStack.EMPTY));
  }

  private void takeResult(final PlayerEntity taker, final ItemStack made) {
    final Optional<BenchBatch> batch =
        pickedRecipe().flatMap(entry -> entry.value().batch(input()));
    if (batch.isEmpty()) {
      return;
    }
    for (int slot = 0; slot < GunsmithingInput.GRID_SIZE; slot++) {
      use(taker, slot, batch.get().taken().get(slot));
    }
    work();
    grid.markDirty();
  }

  private void use(final PlayerEntity taker, final int slot, final int count) {
    if (count == 0) {
      return;
    }
    final ItemStack stack = grid.getHeldStacks().get(slot);
    final ItemStack each = stack.getRecipeRemainder();
    final ItemStack left = each.copyWithCount(each.getCount() * count);
    stack.decrement(count);
    if (stack.isEmpty()) {
      grid.getHeldStacks().set(slot, left);
    } else if (!left.isEmpty()) {
      taker.getInventory().offerOrDrop(left);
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
    if (index == RESULT) {
      moving.getItem().onCraftByPlayer(moving, mover.getWorld(), mover);
    }
    final ItemStack before = moving.copy();
    if (index == RESULT) {
      if (!insertItem(moving, INVENTORY_START, SLOTS_END, true)) {
        return ItemStack.EMPTY;
      }
      slot.onQuickTransfer(moving, before);
    } else if (!moveAcross(moving, index)) {
      return ItemStack.EMPTY;
    }
    if (moving.isEmpty()) {
      slot.setStackNoCallbacks(ItemStack.EMPTY);
    } else {
      slot.markDirty();
    }
    if (moving.getCount() == before.getCount()) {
      return ItemStack.EMPTY;
    }
    slot.onTakeItem(mover, moving);
    if (index == RESULT) {
      mover.dropItem(moving, false);
    }
    return before;
  }

  private boolean moveAcross(final ItemStack moving, final int index) {
    if (index < INVENTORY_START) {
      return insertItem(moving, INVENTORY_START, SLOTS_END, false);
    }
    return insertItem(moving, GRID_START, INVENTORY_START, false)
        || (index < HOTBAR_START
            ? insertItem(moving, HOTBAR_START, SLOTS_END, false)
            : insertItem(moving, INVENTORY_START, HOTBAR_START, false));
  }

  @Override
  public boolean canInsertIntoSlot(final ItemStack stack, final Slot slot) {
    return slot.inventory != result && super.canInsertIntoSlot(stack, slot);
  }

  @Override
  public boolean canUse(final PlayerEntity user) {
    return canUse(context, user, Gunsmithing.bench());
  }

  @Override
  public void onClosed(final PlayerEntity closer) {
    super.onClosed(closer);
    context.run((at, pos) -> dropInventory(closer, grid));
  }
}
