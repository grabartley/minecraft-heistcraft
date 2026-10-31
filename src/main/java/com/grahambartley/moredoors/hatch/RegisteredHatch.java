package com.grahambartley.moredoors.hatch;

public record RegisteredHatch(HatchDefinition definition, HatchBlock block, HatchItem item) {

  public String name() {
    return definition.name();
  }
}
