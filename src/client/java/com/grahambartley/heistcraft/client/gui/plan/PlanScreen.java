package com.grahambartley.heistcraft.client.gui.plan;

import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintInk;
import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintSheet;
import com.grahambartley.heistcraft.client.sound.ClientSoundPlayer;
import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.network.PlanCommitPayload;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.plan.board.PlanBoards;
import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class PlanScreen extends Screen {

  private static final int WIDTH = 312;
  private static final int HEIGHT = 232;
  private static final int PAPER = 128;
  private static final int EDGE = 12;
  private static final int INSET = 12;
  private static final int COLUMN = 138;
  private static final int TITLE_LINE = 23;
  private static final int BODY = 28;
  private static final int LABEL = 11;
  private static final int GEAR_TOP = 154;
  private static final int FOOTER_LINE = 206;
  private static final int COMMIT_WIDTH = 86;
  private static final int NAME_WIDTH = 62;
  private static final int APPROACH_GAP = 3;
  private static final int WAY_IN_TOP = 91;
  private static final int WAY_OUT_TOP = 122;
  private static final int GRID_STEP = 8;

  private final PlanSheet sheet;
  private final PlanDraft draft;
  private final List<ChalkButton> buttons = new ArrayList<>();
  private final List<GearToggle> gear = new ArrayList<>();
  private GearShelf shelf = new GearShelf(0);
  private Optional<PlanRefusal> refusal = Optional.empty();
  private boolean sent;
  private int left;
  private int top;

  public PlanScreen(final PlanSheet sheet) {
    super(Text.translatable(VaultTypes.nameKey(sheet.structure())));
    this.sheet = sheet;
    draft = PlanDraft.of(sheet);
  }

  private boolean shown() {
    return sheet.leading() || sheet.committed().isPresent();
  }

  private int rightColumn() {
    return left + WIDTH - INSET - COLUMN;
  }

  @Override
  protected void init() {
    left = (width - WIDTH) / 2;
    top = (height - HEIGHT) / 2;
    buttons.clear();
    gear.clear();
    if (!shown()) {
      return;
    }
    final int tab = (COLUMN - APPROACH_GAP * 2) / Approach.values().length;
    for (final Approach approach : Approach.values()) {
      add(
          ChalkButton.choice(
              left + INSET + approach.ordinal() * (tab + APPROACH_GAP),
              top + BODY + LABEL,
              tab,
              PlanText.approach(approach),
              () -> draft.approach() == approach,
              () -> draft.approach(approach)));
    }
    add(
        ChalkButton.cycle(
            left + INSET,
            top + WAY_IN_TOP + LABEL,
            COLUMN,
            PlanText.of("screen.way_in"),
            () -> PlanText.way(draft.wayIn()),
            draft::turnWayIn));
    add(
        ChalkButton.cycle(
            left + INSET,
            top + WAY_OUT_TOP + LABEL,
            COLUMN,
            PlanText.of("screen.way_out"),
            () -> PlanText.way(draft.wayOut()),
            draft::turnWayOut));
    for (int row = 0; row < sheet.members().size(); row++) {
      final PlanSheet.Member member = sheet.members().get(row);
      add(
          ChalkButton.cycle(
              rightColumn() + NAME_WIDTH,
              top + BODY + LABEL + row * ChalkButton.HEIGHT,
              COLUMN - NAME_WIDTH,
              Text.literal(member.name()),
              () -> PlanText.role(draft.roleOf(member.id())),
              steps -> draft.turnRole(member.id(), steps)));
    }
    addGear();
    if (sheet.leading()) {
      final ChalkButton commit =
          ChalkButton.choice(
              left + WIDTH - INSET - COMMIT_WIDTH,
              top + FOOTER_LINE + 1,
              COMMIT_WIDTH,
              PlanText.of("screen.commit"),
              () -> false,
              this::commit);
      add(commit);
    }
  }

  private void addGear() {
    shelf = new GearShelf(Registries.ITEM.getOrCreateEntryList(PlanBoards.GEAR).size());
    int index = 0;
    for (final RegistryEntry<Item> entry : Registries.ITEM.iterateEntries(PlanBoards.GEAR)) {
      final Item item = entry.value();
      final Identifier id = Registries.ITEM.getId(item);
      final GearToggle toggle =
          new GearToggle(
              left + INSET + shelf.columnOf(index) * GearToggle.SIZE,
              top + GEAR_TOP + LABEL,
              item,
              () -> draft.brings(id),
              () -> carries(item),
              () -> draft.toggleGear(id));
      toggle.active = sheet.editable();
      gear.add(addDrawableChild(toggle));
      index++;
    }
    stockShelf();
  }

  private void stockShelf() {
    for (int index = 0; index < gear.size(); index++) {
      final GearToggle toggle = gear.get(index);
      toggle.visible = shelf.shows(index);
      toggle.setY(top + GEAR_TOP + LABEL + shelf.rowOf(index) * GearToggle.SIZE);
    }
  }

  private boolean overGear(final double mouseX, final double mouseY) {
    return mouseX >= left + INSET
        && mouseX < left + INSET + GearShelf.IN_ROW * GearToggle.SIZE
        && mouseY >= top + GEAR_TOP
        && mouseY < top + GEAR_TOP + LABEL + GearShelf.ROWS * GearToggle.SIZE;
  }

  private void add(final ChalkButton button) {
    button.active = sheet.editable();
    buttons.add(addDrawableChild(button));
  }

  private boolean carries(final Item item) {
    return client != null
        && client.player != null
        && client.player.getInventory().containsAny(stack -> stack.isOf(item));
  }

  private void commit() {
    if (!sent) {
      sent = true;
      ClientPlayNetworking.send(new PlanCommitPayload(sheet.board(), draft.choices()));
    }
  }

  public void answered(final Optional<PlanRefusal> answer) {
    sent = false;
    refusal = answer;
    if (answer.isEmpty()) {
      close();
    }
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    if (overGear(mouseX, mouseY) && shelf.scroll(-(int) Math.signum(vertical))) {
      stockShelf();
      return true;
    }
    if (super.mouseScrolled(mouseX, mouseY, horizontal, vertical)) {
      ClientSoundPlayer.of(client).playInterface(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 0.25f);
      return true;
    }
    return false;
  }

  @Override
  public void renderBackground(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.renderBackground(context, mouseX, mouseY, delta);
    drawPaper(context);
    drawDrafting(context);
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    context.drawText(
        textRenderer,
        title,
        left + (WIDTH - textRenderer.getWidth(title)) / 2,
        top + INSET,
        BlueprintInk.CHALK,
        false);
    if (!shown()) {
      final Text waiting = PlanText.of("screen.waiting", sheet.members().getFirst().name());
      drawWrapped(
          context,
          waiting,
          left + INSET * 2,
          top + HEIGHT / 2 - textRenderer.fontHeight,
          WIDTH - INSET * 4);
      return;
    }
    label(context, "screen.approach", left + INSET, top + BODY);
    drawWrapped(
        context,
        PlanText.approachHint(draft.approach()),
        left + INSET,
        top + BODY + LABEL + ChalkButton.HEIGHT + 3,
        COLUMN);
    label(context, "screen.way_in", left + INSET, top + WAY_IN_TOP);
    label(context, "screen.way_out", left + INSET, top + WAY_OUT_TOP);
    label(context, "screen.crew", rightColumn(), top + BODY);
    label(context, "screen.gear", left + INSET, top + GEAR_TOP);
    if (shelf.overflows()) {
      final String page = shelf.position() + "/" + shelf.positions();
      context.drawText(
          textRenderer,
          page,
          left + WIDTH - INSET - textRenderer.getWidth(page),
          top + GEAR_TOP,
          BlueprintInk.LINE,
          false);
    }
    for (int row = 0; row < sheet.members().size(); row++) {
      ChalkButton.drawTrimmed(
          context,
          textRenderer,
          Text.literal(sheet.members().get(row).name()),
          rightColumn(),
          top + BODY + LABEL + 3 + row * ChalkButton.HEIGHT,
          NAME_WIDTH - 4,
          row == 0 ? BlueprintInk.CHALK : BlueprintInk.LINE);
    }
    drawFooter(context);
    tooltip(context, mouseX, mouseY);
  }

  private void drawFooter(final DrawContext context) {
    final int room = WIDTH - INSET * 2 - (sheet.leading() ? COMMIT_WIDTH + 4 : 0);
    if (refusal.isPresent()) {
      final Text why = PlanText.refused(refusal.get());
      drawWrapped(context, why, left + INSET, top + FOOTER_LINE, room);
    } else {
      ChalkButton.drawTrimmed(
          context,
          textRenderer,
          footer(),
          left + INSET,
          top + FOOTER_LINE + 4,
          room,
          BlueprintInk.LINE);
    }
  }

  private Text footer() {
    if (sheet.crewInside()) {
      return PlanText.of("screen.crew_inside");
    }
    return sheet.takeWaiting() && sheet.leading()
        ? PlanText.of("screen.take_waiting")
        : PlanText.of("screen.bonus", sheet.bonusPercent());
  }

  private void label(final DrawContext context, final String key, final int x, final int y) {
    context.drawText(textRenderer, PlanText.of(key), x, y, BlueprintInk.CHALK, false);
  }

  private void drawWrapped(
      final DrawContext context, final Text text, final int x, final int y, final int room) {
    int line = y;
    for (final OrderedText row : textRenderer.wrapLines(text, room)) {
      context.drawText(textRenderer, row, x, line, BlueprintInk.LINE, false);
      line += textRenderer.fontHeight;
    }
  }

  private void tooltip(final DrawContext context, final int mouseX, final int mouseY) {
    gear.stream()
        .filter(toggle -> toggle.visible && under(toggle, mouseX, mouseY))
        .findFirst()
        .map(GearToggle::lines)
        .or(
            () ->
                buttons.stream()
                    .filter(button -> under(button, mouseX, mouseY))
                    .findFirst()
                    .flatMap(button -> button.cutText(textRenderer)))
        .ifPresent(lines -> BlueprintInk.drawTooltip(context, textRenderer, lines, mouseX, mouseY));
  }

  private static boolean under(final ClickableWidget widget, final int mouseX, final int mouseY) {
    return mouseX >= widget.getX()
        && mouseX < widget.getRight()
        && mouseY >= widget.getY()
        && mouseY < widget.getBottom();
  }

  private void drawPaper(final DrawContext context) {
    final int middle = PAPER - EDGE * 2;
    for (int x = 0; x < WIDTH; ) {
      final int u = x < EDGE ? x : x >= WIDTH - EDGE ? PAPER - (WIDTH - x) : EDGE;
      final int across = x == 0 || x >= WIDTH - EDGE ? EDGE : Math.min(middle, WIDTH - EDGE - x);
      for (int y = 0; y < HEIGHT; ) {
        final int v = y < EDGE ? y : y >= HEIGHT - EDGE ? PAPER - (HEIGHT - y) : EDGE;
        final int down = y == 0 || y >= HEIGHT - EDGE ? EDGE : Math.min(middle, HEIGHT - EDGE - y);
        context.drawTexture(
            BlueprintSheet.PAPER, left + x, top + y, u, v, across, down, PAPER, PAPER);
        y += down;
      }
      x += across;
    }
  }

  private void drawDrafting(final DrawContext context) {
    final int x1 = left + INSET - 5;
    final int x2 = left + WIDTH - INSET + 5;
    final int y1 = top + INSET - 5;
    final int y2 = top + HEIGHT - INSET + 5;
    final int titleLine = top + TITLE_LINE;
    final int footerLine = top + FOOTER_LINE - 2;
    for (int x = x1 + GRID_STEP; x < x2; x += GRID_STEP) {
      context.fill(x, titleLine + 1, x + 1, footerLine, BlueprintInk.GRID);
    }
    for (int y = titleLine + GRID_STEP; y < footerLine; y += GRID_STEP) {
      context.fill(x1 + 1, y, x2 - 1, y + 1, BlueprintInk.GRID);
    }
    context.drawBorder(x1, y1, x2 - x1, y2 - y1, BlueprintInk.LINE);
    context.fill(x1, titleLine, x2, titleLine + 1, BlueprintInk.LINE);
    context.fill(x1, footerLine, x2, footerLine + 1, BlueprintInk.LINE);
  }

  @Override
  public boolean shouldPause() {
    return false;
  }
}
