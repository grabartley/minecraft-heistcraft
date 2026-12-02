# ADR 0025: The picking pose is keyframe data on the vanilla player model

- **Status:** Accepted
- **Date:** 2026-09-19

## Context

Issue [#53](https://github.com/grabartley/minecraft-heistcraft/issues/53) makes lockpicking visible: a player working a lock plays a picking animation that every nearby player can see, and the server drives it so a modified client cannot pick invisibly. That needs an animation asset, which issue [#44](https://github.com/grabartley/minecraft-heistcraft/issues/44) owns.

The obvious route is a rigged model with an animation file, the way this family's other mods animate their entities. Issue [#44](https://github.com/grabartley/minecraft-heistcraft/issues/44) was written on that assumption and said so, claiming the mod already depends on GeckoLib. It does not. `build.gradle` declares Fabric API, and Mod Menu, JEI and EMI as compile-only integrations, and [ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md) is explicit that a dependency is declared when it is used and not before.

The subject also fights the rigged-model route. GeckoLib animates a GeckoLib model. The thing being animated here is the vanilla `PlayerEntityModel`, worn by every player on the server, textured by their own skin, and already posed each frame by vanilla for sneaking, swimming, riding and item use. Replacing that model for players who happen to be picking a lock means owning the render path for a vanilla entity, and reconciling a rig's output with the vanilla pose that other mods and vanilla itself keep writing.

What the animation actually needs to say is small: four bones, three angles each, over a loop of about a second and a half.

## Decision

**The picking animation ships as keyframe data applied to the vanilla player model's own parts, not as a rigged model.**

`assets/heistcraft/animation/lockpick_pose.json` holds the loop: its length in ticks and keyframes giving pitch, yaw and roll in degrees for the body, head, left arm and right arm. `PickPoseTracks` parses it, `PickPoseTrack` interpolates between keyframes and wraps at the loop, and the renderer that issue [#53](https://github.com/grabartley/minecraft-heistcraft/issues/53) adds writes the resulting angles onto the model parts vanilla already built. A track also carries a resting frame to blend in and out of, which the shipped pose leaves at the vanilla stance so a player entering or leaving the pose eases out of whatever they were already doing.

The seam is an invariant, not a review note. `PickPoseTrack` refuses a track whose first keyframe is not on tick 0, whose last keyframe does not land on the loop tick, or whose last pose differs from its first, so a loop that would visibly jump fails at load rather than in front of a player.

## Consequences

No new dependency, no second player model, and no ownership of the vanilla player render path beyond the angles this mod writes. The pose composes with whatever vanilla did first rather than replacing it, and retuning the animation is an edit to one file of angles rather than a trip through a model editor.

The drawbacks accepted:

- **Four bones is the whole vocabulary.** Fingers, a separate pick prop, or anything that is not a rotation of a part the vanilla model already has cannot be expressed. If the pose later needs more than the player model can say, this record is the thing to supersede.
- **Linear interpolation only.** There is no easing, and a pose that needs a snap followed by a settle has to spend keyframes on it. The picking loop is small enough that this is cheap; a longer or more theatrical animation would feel mechanical.
- **Degrees in a file are hard to judge without rendering them.** The tests hold the loop to what makes it legible, that the picking arm stays forward, that the head stays down, and that the arm swings far enough across the loop to read at a distance, but the final call on whether it looks right is a screenshot from the game, which arrives with the renderer in issue [#53](https://github.com/grabartley/minecraft-heistcraft/issues/53).
- **The track is read from the mod jar, not through the resource manager.** The loader takes the asset off the classpath and memoizes it, so a resource pack cannot override the animation the way it overrides a texture. Serving it through `ResourceManager` means a client reload listener, which belongs with the renderer in [#53](https://github.com/grabartley/minecraft-heistcraft/issues/53) rather than ahead of it.
- **Nothing in this repository reads the asset yet.** The data, its parser and its tests ship ahead of the renderer, so until issue [#53](https://github.com/grabartley/minecraft-heistcraft/issues/53) lands the only thing exercising them is the test source set.
