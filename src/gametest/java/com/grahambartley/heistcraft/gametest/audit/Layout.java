package com.grahambartley.heistcraft.gametest.audit;

import java.util.List;

public record Layout(
    String name, StructureDef structure, List<PlacedPiece> pieces, List<AuditFault> problems) {}
