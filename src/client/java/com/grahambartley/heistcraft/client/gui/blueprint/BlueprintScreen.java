package com.grahambartley.heistcraft.client.gui.blueprint;

import com.grahambartley.heistcraft.client.sound.ClientSoundPlayer;
import com.grahambartley.heistcraft.plan.BlueprintItem;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.BlueprintText;
import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import com.grahambartley.heistcraft.plan.RoomMark;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class BlueprintScreen extends Screen {

  public static final int CHALK = 0xFFF0F8FF;
  public static final int LINE = 0xFF9ECFFF;
  public static final int GRID = 0x2A9ECFFF;
  public static final int ROOM_FILL = 0x269ECFFF;
  public static final int OTHER_LEVEL = 0x669ECFFF;
  private static final int GRID_STEP = 8;
  private static final int FRAME_GAP = 4;
  private static final int MOST_SIZE = 256;
  private static final float INSET_SHARE = 0.09f;
  private static final int BUTTON = 20;
  private static final int HOVER_REACH = 4;

  private final Hand hand;
  private BlueprintRecord record = BlueprintRecord.BLANK;
  private int level;
  private int mapLeft;
  private int mapTop;
  private int mapSize;
  private int inset;
  private BlueprintLayout layout;
  private ButtonWidget down;
  private ButtonWidget up;

  public BlueprintScreen(final Hand hand) {
    super(Blueprints.blueprint().getName());
    this.hand = hand;
  }

  private Optional<ItemStack> held() {
    return Optional.ofNullable(client)
        .map(found -> found.player)
        .map(player -> player.getStackInHand(hand))
        .filter(stack -> stack.isOf(Blueprints.blueprint()));
  }

  @Override
  protected void init() {
    record = held().map(BlueprintItem::recordOf).orElse(BlueprintRecord.BLANK);
    mapSize = Math.min(MOST_SIZE, Math.min(width - 20, height - BUTTON - 20));
    mapLeft = (width - mapSize) / 2;
    mapTop = (height - mapSize - BUTTON - 4) / 2;
    inset = Math.round(mapSize * INSET_SHARE);
    layOut();
    final int buttonsY = mapTop + mapSize + 4;
    down =
        addDrawableChild(
            ButtonWidget.builder(Text.literal("<"), button -> turnTo(level - 1))
                .dimensions(mapLeft, buttonsY, BUTTON, BUTTON)
                .build());
    up =
        addDrawableChild(
            ButtonWidget.builder(Text.literal(">"), button -> turnTo(level + 1))
                .dimensions(mapLeft + mapSize - BUTTON, buttonsY, BUTTON, BUTTON)
                .build());
    refreshButtons();
  }

  private void layOut() {
    final int titleRoom = textRenderer.fontHeight + 4;
    final int ink = mapSize - inset * 2 - titleRoom;
    layout =
        BlueprintLayout.of(
            record,
            mapLeft + inset + (mapSize - inset * 2 - ink) / 2,
            mapTop + inset + titleRoom,
            ink);
    level = Math.clamp(level, 0, layout.levels() - 1);
  }

  @Override
  public void tick() {
    final Optional<ItemStack> stack = held();
    if (stack.isEmpty()) {
      close();
      return;
    }
    final BlueprintRecord current = BlueprintItem.recordOf(stack.get());
    if (!current.equals(record)) {
      record = current;
      layOut();
      refreshButtons();
    }
  }

  private void turnTo(final int target) {
    final int next = Math.clamp(target, 0, layout.levels() - 1);
    if (next != level) {
      level = next;
      ClientSoundPlayer.of(client).playInterface(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0f, 1.0f);
    }
    refreshButtons();
  }

  private void refreshButtons() {
    final boolean pages = layout.levels() > 1;
    down.visible = pages;
    up.visible = pages;
    down.active = level > 0;
    up.active = level < layout.levels() - 1;
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    if (vertical != 0) {
      turnTo(level + (vertical > 0 ? 1 : -1));
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    context.drawTexture(
        BlueprintSheet.PAPER, mapLeft, mapTop, 0, 0, mapSize, mapSize, mapSize, mapSize);
    drawDrafting(context);
    final Text heading = record.binding().map(BlueprintText::structure).orElse(getTitle());
    context.drawText(
        textRenderer,
        heading,
        mapLeft + (mapSize - textRenderer.getWidth(heading)) / 2,
        mapTop + inset,
        CHALK,
        false);
    final Optional<Text> notice = notice();
    if (notice.isPresent()) {
      drawNotice(context, notice.get());
    } else {
      drawPlan(context);
    }
    if (layout.levels() > 1) {
      final Text label =
          Text.translatable(BlueprintText.key("screen.level"), level + 1, layout.levels());
      context.drawCenteredTextWithShadow(
          textRenderer, label, width / 2, mapTop + mapSize + 10, 0xFFFFFFFF);
    }
    hovered(mouseX, mouseY)
        .ifPresent(lines -> context.drawTooltip(textRenderer, lines, mouseX, mouseY));
  }

  private Optional<Text> notice() {
    if (record.binding().isEmpty()) {
      return Optional.of(Text.translatable(BlueprintText.key("screen.unbound")));
    }
    if (record.outOfDate()) {
      return Optional.of(Text.translatable(BlueprintText.key("screen.out_of_date")));
    }
    if (record.rooms().isEmpty() && record.routes().isEmpty()) {
      return Optional.of(Text.translatable(BlueprintText.key("screen.empty")));
    }
    return Optional.empty();
  }

  private void drawNotice(final DrawContext context, final Text notice) {
    final int wrap = mapSize - inset * 2;
    final int lines = textRenderer.wrapLines(notice, wrap).size();
    final int y = mapTop + (mapSize - lines * textRenderer.fontHeight) / 2;
    context.drawTextWrapped(textRenderer, notice, mapLeft + inset, y, wrap, LINE);
  }

  private void drawDrafting(final DrawContext context) {
    final int left = mapLeft + inset - FRAME_GAP;
    final int top = mapTop + inset - FRAME_GAP;
    final int right = mapLeft + mapSize - inset + FRAME_GAP;
    final int bottom = mapTop + mapSize - inset + FRAME_GAP;
    final int titleLine = mapTop + inset + textRenderer.fontHeight + 1;
    for (int x = left + GRID_STEP; x < right; x += GRID_STEP) {
      context.fill(x, titleLine + 1, x + 1, bottom, GRID);
    }
    for (int y = titleLine + GRID_STEP; y < bottom; y += GRID_STEP) {
      context.fill(left + 1, y, right - 1, y + 1, GRID);
    }
    context.drawBorder(left, top, right - left, bottom - top, LINE);
    context.drawBorder(left - 2, top - 2, right - left + 4, bottom - top + 4, LINE);
    context.fill(left, titleLine, right, titleLine + 1, LINE);
  }

  private void drawPlan(final DrawContext context) {
    for (final CasedRoom room : record.rooms()) {
      if (!layout.onLevel(room, level)) {
        outline(context, layout.rect(room.box()), OTHER_LEVEL);
      }
    }
    for (final CasedRoom room : record.rooms()) {
      if (layout.onLevel(room, level)) {
        final BlueprintLayout.Rect rect = layout.rect(room.box());
        context.fill(rect.x1(), rect.y1(), rect.x2(), rect.y2(), ROOM_FILL);
        outline(context, rect, LINE);
      }
    }
    for (final GuardRoute route : record.routes()) {
      drawRoute(context, route);
    }
    for (final CasedRoom room : record.rooms()) {
      if (layout.onLevel(room, level)) {
        for (final RoomMark mark : room.marks()) {
          icon(context, BlueprintSheet.of(mark.kind()), mark.pos());
        }
      }
    }
  }

  private void drawRoute(final DrawContext context, final GuardRoute route) {
    final List<BlockPos> stops = route.stops();
    for (int index = 0; index + 1 < stops.size(); index++) {
      final BlockPos from = stops.get(index);
      final BlockPos to = stops.get(index + 1);
      if (layout.onLevel(from, level) && layout.onLevel(to, level)) {
        line(
            context,
            layout.centreX(from),
            layout.centreY(from),
            layout.centreX(to),
            layout.centreY(to));
      }
    }
    for (final BlockPos stop : stops) {
      if (layout.onLevel(stop, level)) {
        icon(
            context,
            route.patrols() ? BlueprintSheet.PATROL_STOP : BlueprintSheet.GUARD_POST,
            stop);
      }
    }
  }

  private void icon(final DrawContext context, final BlueprintSheet icon, final BlockPos pos) {
    final int half = BlueprintSheet.ICON / 2;
    context.drawTexture(
        BlueprintSheet.TEXTURE,
        layout.centreX(pos) - half,
        layout.centreY(pos) - half,
        icon.region().x(),
        icon.region().y(),
        BlueprintSheet.ICON,
        BlueprintSheet.ICON,
        BlueprintSheet.SHEET_WIDTH,
        BlueprintSheet.SHEET_HEIGHT);
  }

  private static void outline(
      final DrawContext context, final BlueprintLayout.Rect rect, final int color) {
    context.drawBorder(rect.x1(), rect.y1(), rect.x2() - rect.x1(), rect.y2() - rect.y1(), color);
  }

  private static void line(
      final DrawContext context, final int x0, final int y0, final int x1, final int y1) {
    final int dx = Math.abs(x1 - x0);
    final int dy = -Math.abs(y1 - y0);
    final int stepX = x0 < x1 ? 1 : -1;
    final int stepY = y0 < y1 ? 1 : -1;
    int error = dx + dy;
    int x = x0;
    int y = y0;
    int drawn = 0;
    while (true) {
      if ((drawn++ & 2) == 0) {
        context.fill(x, y, x + 1, y + 1, CHALK);
      }
      if (x == x1 && y == y1) {
        return;
      }
      final int twice = error * 2;
      if (twice >= dy) {
        error += dy;
        x += stepX;
      }
      if (twice <= dx) {
        error += dx;
        y += stepY;
      }
    }
  }

  private Optional<List<Text>> hovered(final int mouseX, final int mouseY) {
    if (notice().isPresent()) {
      return Optional.empty();
    }
    for (final GuardRoute route : record.routes()) {
      for (final BlockPos stop : route.stops()) {
        if (layout.onLevel(stop, level)
            && Math.abs(layout.centreX(stop) - mouseX) <= HOVER_REACH
            && Math.abs(layout.centreY(stop) - mouseY) <= HOVER_REACH) {
          return Optional.of(List.of(RoomTooltip.guard(route)));
        }
      }
    }
    return layout.roomAt(record.rooms(), level, mouseX, mouseY).map(RoomTooltip::of);
  }

  @Override
  public boolean shouldPause() {
    return false;
  }
}
