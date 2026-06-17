# Simple Maze Game — Android (Java)

| Field        | Value                              |
|--------------|-------------------------------------|
| **Course**   | Introduction to Mobile Systems      |
| **Lab**      | Lab Assignment 5 — Simple Maze Game |
| **Name**     | Nuraiym Yerzhanova                  |
| **Student ID** | 47151                             |

---

## Description

A simple maze navigation game for Android built with Java and XML layouts.
The player starts in a room marked with a special start bit and navigates
through a 4×4 grid using Left/Right/Up/Down buttons. Movement is one-way —
a room's bitmask only controls exits from that room, not entry permissions
from neighbours. The game ends immediately upon entering the room with value 0.

---

## Bitmask Encoding

| Value | Direction |
|-------|-----------|
| 1     | Left      |
| 2     | Right     |
| 4     | Up        |
| 8     | Down      |
| 16    | Start room marker (ignored for door checks) |
| 0     | End / Exit room |

---

## Mandatory Maze (from lab spec)

{10,  8, 10,  9}

{28,  1,  0, 12}

{12, 10,  9, 13}

{ 6,  5,  6,  5}

- **Start room:** [1][0] = 28 (16 + UP + DOWN)
- **End room:** [1][2] = 0
- **Verified solvable** in 12 moves using BFS traversal during development.

---

## Screens

| Screen | Description |
|--------|-------------|
| Start Screen | Welcome screen with Start Game button |
| Game Screen | 4 directional buttons, room coordinates display, bitmask-driven button states |
| Result Screen | Shows total moves, Restart and Back to Menu buttons |

---

## How to Build

1. Clone the repository
2. Open in Android Studio
3. Wait for Gradle sync
4. Run on any device with API 24+

---

## Lab Checklist

- [x] Start screen with Start button
- [x] Maze stored as 2D integer array (mandatory grid included)
- [x] Door bitmask uses bits 1/2/4/8 exactly as specified
- [x] One-way movement respected (no auto-mirrored doors)
- [x] Buttons show color/enabled state based on bitmask
- [x] Boundary validation prevents out-of-grid movement
- [x] Game ends on room value 0, shows Result screen
- [x] Start room marked with bit 16
- [x] Restart and Back to Menu options on Result screen
