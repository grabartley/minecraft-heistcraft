package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.sound.SoundCategory;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class SoundPlayerGameTest implements FabricGameTest {

  private static final String BATCH = "sound-player";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 20;
  private static final BlockPos SOURCE = new BlockPos(2, 1, 2);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSoundReachesEveryPlayerInsideItsRadiusAndNoOneOutside(TestContext context) {
    final ConnectedTestPlayer near = KnockTestSupport.listener(context, SOURCE.south(2));
    final ConnectedTestPlayer edge = KnockTestSupport.listener(context, SOURCE.east(4));
    final ConnectedTestPlayer far = KnockTestSupport.listener(context, SOURCE.west(5));

    SoundPlayer.shared()
        .atBlock(
            context.getWorld(),
            context.getAbsolutePos(SOURCE),
            SoundCue.block(ModSounds.rattle(), 1.0f, 1.0f).reaching(5));

    context.assertTrue(
        KnockTestSupport.heardAt(context, near, SOURCE).size() == 1, "Near should hear it");
    context.assertTrue(
        KnockTestSupport.heardAt(context, edge, SOURCE).size() == 1, "Edge should hear it");
    context.assertTrue(
        KnockTestSupport.heardAt(context, far, SOURCE).isEmpty(),
        "Just past the edge should not hear it");
    near.close();
    edge.close();
    far.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSoundSkipsThePlayerWhoseClientAlreadyPlayedIt(TestContext context) {
    final ConnectedTestPlayer actor = KnockTestSupport.listener(context, SOURCE.south());
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, SOURCE.south(2));

    SoundPlayer.shared()
        .atBlockFor(
            context.getWorld(),
            actor.player(),
            context.getAbsolutePos(SOURCE),
            SoundCue.block(ModSounds.lock(), 1.0f, 1.0f));

    context.assertTrue(
        KnockTestSupport.heardAt(context, actor, SOURCE).isEmpty(),
        "The player who acted heard it on their own client already");
    context.assertTrue(
        KnockTestSupport.heardAt(context, onlooker, SOURCE).size() == 1,
        "Everyone else nearby should hear it");
    actor.close();
    onlooker.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayersOwnSoundPlaysWhereTheyStandInTheirMixer(TestContext context) {
    final ConnectedTestPlayer actor = KnockTestSupport.listener(context, SOURCE);
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, SOURCE.south(2));

    SoundPlayer.shared()
        .atEntity(
            actor.player(), SoundCue.block(ModSounds.pick(), 0.5f, 1.0f).in(SoundCategory.PLAYERS));

    final List<RangedSoundPayload> heard = onlooker.receivedSounds();
    context.assertTrue(heard.size() == 1, "The onlooker should hear it, got " + heard);
    context.assertTrue(
        heard.get(0).pos().equals(actor.player().getPos()),
        "The sound should come from where the player stands");
    context.assertTrue(
        heard.get(0).category() == SoundCategory.PLAYERS, "It should play in the players mixer");
    context.assertTrue(actor.receivedSounds().isEmpty(), "The actor heard it locally already");
    actor.close();
    onlooker.close();
    context.complete();
  }
}
