package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;

public record AuditFixture(VaultFixture kind, int x, int y, int z) {}
