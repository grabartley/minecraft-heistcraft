package com.grahambartley.moredoors.gametest.audit;

import com.grahambartley.moredoors.vault.site.VaultFixture;

public record AuditFixture(VaultFixture kind, int x, int y, int z) {}
