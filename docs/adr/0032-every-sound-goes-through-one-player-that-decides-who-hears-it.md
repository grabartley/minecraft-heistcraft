# ADR 0032: Every sound goes through one player that decides who hears it

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

Knocks and doorbells need a radius and a volume an operator can set separately ([KNOCK-12](../prd.md)). Vanilla cannot do that. `World.playSound` sends to everyone within sixteen blocks times the volume, and the client fades the sound out over the same distance. A volume above one only makes the sound reach further, and a volume below one never reaches past sixteen blocks. So the two settings would be one setting.

Before this change the mod also played its sounds several ways: lock sounds through `World.playSound`, the keyring through `PlayerEntity.playSound`, and the lockpicking screen through the client's sound manager directly. Each call site chose its own reach and its own mixer.

## Decision

**Every sound the mod plays goes through one server-side `SoundPlayer`.** A call describes the sound as a `SoundCue`: the sound, the mixer category, the volume, the pitch, and the radius in blocks. The player sends a `RangedSoundPayload` to every player whose eyes are within that radius. Lock feedback, pin cues, door and saloon swings, door placement, keyring clicks, the doorbell's button click, knocks, and the chime all use it. A sound whose acting player already heard it on their own client, such as a saloon swing or a keyring click, names that player so they are skipped, which is the same rule vanilla uses.

**The client plays every sound through one `ClientSoundPlayer`.** A ranged payload becomes a `RangedSoundInstance` that turns off the engine's own distance fade and fades linearly from full volume at the source to silence at the radius, following the listener as they move. The lockpicking screen's interface cues go through the same class.

**The sound registry is one class.** `ModSounds` registers every sound event the mod defines, replacing the separate lock and knock registries.

The payload is sent without checking that the client registered the channel, the same as the config sync. A client cannot join without this mod, because the mod's blocks and items are in the registry sync, so every connected player can play it.

## Consequences

Radius and volume are independent. A doorbell can be quiet and still carry across a courtyard, or loud and heard only in the hall. Block sounds that used vanilla before keep their reach, because a cue's default radius is vanilla's sixteen blocks and the fade is the same straight line vanilla uses. Adding a sound is one registration and one cue.

The drawbacks accepted:

- **A sound's variant is chosen per client.** Vanilla sends a seed so every client picks the same take of a sound with several takes. The payload does not, so two players can hear different knock takes of the same knock.
- **A ranged sound is one packet per listener,** where vanilla's is one broadcast. For a door, a doorbell, or a lock that is a handful of packets.
- **Vanilla's own sounds are untouched.** A vanilla door opening, a vanilla button clicking, and block break sounds still go through vanilla. The rule covers the sounds this mod plays.
