package com.grahambartley.heistcraft.vault.heat;

import java.util.Optional;
import java.util.UUID;

public record HeatCause(HeatSource source, Optional<UUID> player) {}
