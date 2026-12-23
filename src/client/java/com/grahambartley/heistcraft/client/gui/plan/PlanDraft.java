package com.grahambartley.heistcraft.client.gui.plan;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Identifier;

public final class PlanDraft {

  private final List<VaultWay> ways;
  private final Map<UUID, Role> roles = new LinkedHashMap<>();
  private final Set<Identifier> gear = new LinkedHashSet<>();

  private Approach approach;
  private VaultWay wayIn;
  private VaultWay wayOut;

  private PlanDraft(final PlanSheet sheet) {
    final Optional<PlanChoices> plan = sheet.committed();
    ways = new ArrayList<>(sheet.ways());
    approach = plan.map(PlanChoices::approach).orElse(Approach.GHOST);
    wayIn = keep(sheet, plan.map(PlanChoices::wayIn));
    wayOut = keep(sheet, plan.map(PlanChoices::wayOut));
    plan.ifPresent(choices -> gear.addAll(choices.gear()));
    final Map<UUID, Role> chosen = plan.map(PlanChoices::roles).orElse(Map.of());
    for (int index = 0; index < sheet.members().size(); index++) {
      final UUID member = sheet.members().get(index).id();
      final Role role = chosen.get(member);
      if (role != null) {
        roles.put(member, role);
      } else if (sheet.editable()) {
        roles.put(member, Role.values()[index % Role.values().length]);
      }
    }
  }

  public static PlanDraft of(final PlanSheet sheet) {
    return new PlanDraft(sheet);
  }

  private static VaultWay keep(final PlanSheet sheet, final Optional<VaultWay> way) {
    return way.filter(chosen -> !sheet.leading() || sheet.ways().contains(chosen))
        .orElse(VaultWay.MAIN);
  }

  public Approach approach() {
    return approach;
  }

  public VaultWay wayIn() {
    return wayIn;
  }

  public VaultWay wayOut() {
    return wayOut;
  }

  public Optional<Role> roleOf(final UUID member) {
    return Optional.ofNullable(roles.get(member));
  }

  public boolean brings(final Identifier item) {
    return gear.contains(item);
  }

  public void approach(final Approach chosen) {
    approach = chosen;
  }

  public void turnWayIn(final int steps) {
    wayIn = turned(ways, wayIn, steps);
  }

  public void turnWayOut(final int steps) {
    wayOut = turned(ways, wayOut, steps);
  }

  public void turnRole(final UUID member, final int steps) {
    roles.computeIfPresent(member, (id, role) -> turned(List.of(Role.values()), role, steps));
  }

  public void toggleGear(final Identifier item) {
    if (!gear.remove(item)) {
      gear.add(item);
    }
  }

  public PlanChoices choices() {
    return new PlanChoices(approach, wayIn, wayOut, roles, List.copyOf(gear));
  }

  private static <T> T turned(final List<T> options, final T current, final int steps) {
    return options.get(Math.floorMod(options.indexOf(current) + steps, options.size()));
  }
}
