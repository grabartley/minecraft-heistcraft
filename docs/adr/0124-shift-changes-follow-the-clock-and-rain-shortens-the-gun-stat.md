# ADR 0124: Shift changes follow the clock, and rain shortens the gun stat

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

Half the guards of a vault leave their posts for 30 seconds at in-game dawn and dusk. Time of day can stand still, jump when players sleep, or be set by a command. Guards can be saved and unloaded half way through, and a vault nobody is near must do no work.

Rain makes every heard-at range 75% as far. Guards, villagers, animals, monsters, sculk and other players each look up how far a shot carries in their own code, and the shared guns module looks it up again for the sound it plays.

## Decision

**A shift change is a world tick, not a time of day.** `ShiftClock` watches for the time of day reaching dawn or dusk, and from then on counts in world ticks. With the daylight cycle off, a world stopped at dusk has one change instead of an endless one, and loading a world already at dusk starts none. The next change is worked out from the time of day alone, so `ShiftChanges.nextAt` needs no state and never disagrees with what players see on a clock.

**Each run counts the changes it took part in.** The count picks the half that leaves, so the halves take turns even if nobody was near for a change in between. The run also keeps when its last change began, so the same change never counts twice.

**A vault joins a change in its first second or not at all.** Joining later would use up a turn while the guards had no time left to walk off, so a crew arriving late finds everyone at their posts.

**A guard carries when his change began and where he left from.** What he should be doing follows from that and the world's time, so a guard who was unloaded, chased someone or had a noise to check knows to go back without anything telling him. A Turnkey on his round is rarely at his post, and the nearest stop of his round can be on the far side of a wall. The spot he left from is one he can always walk back to, in about the time it took him to leave.

**A guard walks to the barracks, or to a stop on the Turnkeys' round if there are none far enough off.** Stops on the round are places guards can walk to. A random spot inside a building is mostly wall or roof, so a stroll is the last resort. Walking out of sight and vanishing would leave a player who followed him with nothing to find. He is still a guard while he is away, and still notices crimes. On the way off he stops short of any step down that he could not climb back up, such as a ledge in a lift shaft, because he has to come back the same way.

**Guards walk over rails.** Minecraft's own mobs refuse to step onto a rail. In the Mint, where rails cross the floor, that sends a guard on a long way round and leaves him stuck on the track, so guards treat a rail as open floor.

**A guard ignores an open door while another guard is on the move beside it.** Guards leave doors open for a moment as they pass. Without this, a shift change would raise heat for doors no player touched.

**Rain changes the gun's heard-at stat.** `RainCover` listens to `GunEvents.STATS`, which every reader of the stat already goes through, so all of them agree on how far one shot carries. Explosions, grenade bursts and noisemakers are not guns, so they ask `RainCover` directly. The sound of a blast that breaks blocks is Minecraft's own and has no heard-at range, so rain leaves it alone.

**Cover depends on the noise, not the listener.** It needs rain falling at the spot, so a roof that hides the sky, snow and dry biomes give none.

## Consequences

- With the daylight cycle off and the time never moving, guards never change shift.
- A guard with a long way to the barracks turns back before he gets there. In a cramped vault he may end up close to his post.
- A guard who is walking back when his 30 seconds end arrives late. If he cannot get back at all he gives up and takes up his usual duties where he is.
- A player who holds a door open beside a walking guard is not reported for that door until the guard has passed.
- Anything that reads the heard-at stat of a gun held in the rain gets the shortened distance. No screen shows that stat.
