# Cad Optimizer

A modular Fabric optimization mod for Minecraft Java Edition 26.4, with a focus on Android devices.

## Goals

- Measure frame times and performance consistently.
- Collect diagnostics to help identify performance problems.
- Add independent, configurable optimizations.
- Preserve visual quality wherever possible.

## Development status

Early development. The initial project structure and build configuration are being prepared.

## Compatibility

Target Minecraft version: 26.4

Target mod loader: Fabric



## Branding

![Cad Optimizer lightning logo](assets/cad-optimizer-logo.svg)

The lightning emblem is the project's visual identity. A PNG export is still needed before registering it as the in-game Fabric/Mod Menu icon.

## Current HUD controls

- Brightness slider: 0–100%, applied while PvP mode and brightness are enabled.
- HUD element selection with separate X/Y sliders.
- X/Y sliders display pixel positions for more precise placement.
- HUD positions are saved when the settings screen is closed or a slider is released.
- The old tree emblem has been removed from the FPS display.


## Settings screen update

The configuration screen exposes the FPS, movement, coordinates, PvP, brightness, HUD scale, HUD position, and background-opacity controls. HUD size is selected per element, so movement and coordinates are no longer limited to the FPS element's size control. The screen includes a preview of the selected HUD element even when that element is currently hidden in-game, making the sprint/swim indicator discoverable while configuring it.

The screen also reports whether Sodium, Lithium, FerriteCore, and ImmediatelyFast are installed. This is detection only: it does not disable or modify other mods. Automatic disabling must be implemented per optimization and verified for compatibility before it can be considered safe.
