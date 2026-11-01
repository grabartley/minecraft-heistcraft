package com.grahambartley.moredoors.gametest.audit;

import java.util.OptionalInt;

public record StructureDef(
    String name, String startPool, int depth, OptionalInt groundY, boolean buried) {}
