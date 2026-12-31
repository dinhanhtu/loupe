# Floating pill lens

## Problem
The lens is a fixed-size bordered oval (iOS `MagnifierOverlay`: 260x124 pt; Android `LensView`: up to 280x140 dp).
It stays on screen at full size even when not in use, and the red ring is not wanted.

## Goal
A movable magnifier that is a wide pill while in use and a small circle in a corner when idle.

## Scope
- In use: pill (capsule) at 90% of screen width, draggable, no visible border.
- Idle: minimised to a circle (about 56 pt/dp) in a bottom corner; tap to expand.
- Minimise through a small button on the pill (proposed).
- Zoom presets stay `1.5x`, `2x`, `3x`, `4x`.
- iOS: the Photos tab lens. The Camera tab keeps its full-screen zoom (proposed).

## Constraints
- A 90% pill can move only 5% of the width to each side. If the magnified point is the pill's centre,
  the outer ~22% on each side is unreachable at 2x (~34% at 4x). Horizontal drag must therefore map the
  magnified point across the full content width, independently of the pill's position.
- Without a border the lens edge can vanish into similar content: use a soft shadow, not a stroke.
- iOS cannot float over other apps.

## Decisions
- Android keeps floating over other apps.
- Minimise is a `–` button on the pill; the iOS Camera tab is unchanged.
