---
name: door-sounds
description: Give a door or block in HeistCraft fitting sounds. Use when adding a door, when a door sounds wrong, or when a door moves in silence.
---

# Door Sounds

Every door needs a fitting sound for every effect: open, close, break, step, hit, place, knock, and travel if it moves for more than a moment. Use vanilla first, CC0 next, and synthesise last.

## Vanilla First

A new sound does not need a new file. An entry in `sounds.json` can point at a vanilla event and retune it, which sounds native and costs nothing:

```json
"block.stone_door.open": {
  "subtitle": "heistcraft.subtitles.stone_door.open",
  "sounds": [{ "name": "minecraft:block.stone.place", "type": "event", "volume": 0.7, "pitch": 0.6 }]
}
```

Two or three entries give variety. Pitch does most of the work: lower reads heavier.

## Wiring

- Add the event to `DoorSoundEvents`, which `ModSounds.register()` registers.
- Add the subtitle to `en_us.json`. `ModSoundsTest` checks both.
- **The set wins.** `DoorBlock` overwrites `.sounds()` with `BlockSetType.soundType()`, so a style's break and step sounds come from its `BlockSetType` in `ModBlockSetTypes`. Its settings must declare the same group, and `ModDoorsTest` checks that.
- A panel door's travel comes from `panelSounds()`. A leaf door's comes from `travel()` and `travelEveryTicks()`.
- Every sound goes through `SoundPlayer`. A door refusal goes through `RefusalFeedback`, so only the acting player hears it. A locked door's rattle stays public, because anyone nearby should hear someone trying it.
- A silent door stays silent on every path, per [ADR 0036](../../../docs/adr/0036-a-silent-door-is-named-by-a-tag-and-quiet-on-every-path.md).

## Checking

An agent cannot hear. Tests prove a sound is wired. Whether it sounds right is for a person, so say so in the handoff rather than claiming it.
