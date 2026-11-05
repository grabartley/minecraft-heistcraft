package com.grahambartley.moredoors.tools.structures.template;

public record Jigsaw(
    Pos pos, String facing, String name, String target, String pool, String finalState) {

  public Jigsaw moved(final Pos to, final String newFinalState) {
    return new Jigsaw(to, facing, name, target, pool, newFinalState);
  }
}
