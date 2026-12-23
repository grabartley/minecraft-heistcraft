package com.grahambartley.heistcraft.plan.board;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlanSheetTest {

  @ParameterizedTest
  @CsvSource({"true,false,true", "false,false,false", "true,true,false", "false,true,false"})
  @DisplayName("only a leader whose crew is outside can change the plan")
  void editable(final boolean leading, final boolean inside, final boolean expected) {
    final PlanSheet sheet =
        new PlanSheet(
            BlockPos.ORIGIN,
            VaultTypes.BANK,
            leading,
            inside,
            false,
            15,
            List.of(VaultWay.MAIN),
            List.of(new PlanSheet.Member(new UUID(0, 1), "Ada")),
            Optional.empty());

    assertEquals(expected, sheet.editable());
  }
}
