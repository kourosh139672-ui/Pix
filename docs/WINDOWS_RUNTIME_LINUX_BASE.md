# PixPC Windows App Runtime (Linux host)

## Goal
PixPC is an Android application with a Linux-kernel host environment. It aims to render and manage compatible Windows desktop apps inside PixPC windows. It is **not** a Windows virtual machine and does not boot a Windows OS.

## Planned architecture
- **Android host:** Android app and device's Linux kernel.
- **Compatibility layer:** a supported Wine-based user-space layer, subject to licensing and build compatibility.
- **CPU translation:** optional translation for incompatible instruction sets, only where supported and legally distributable.
- **Graphics/audio/input bridge:** integrate a compatible graphics translation and input/audio bridge.
- **PixPC window surface:** display runtime output inside a managed app window.

## Current status
The Kotlin runtime interface and manager are scaffolding. No compatibility engine, binary execution, CPU translation, or graphics bridge is bundled yet.

## Milestones
1. Define runtime lifecycle and app-window integration.
2. Select a maintained, license-compatible runtime integration and target ABI.
3. Build and package native dependencies for supported Android devices.
4. Connect graphics, audio, keyboard, mouse, and storage permissions.
5. Add app installation/import UI and isolation controls.
6. Test compatibility, performance, and stability on actual devices.

## Constraints
Compatibility varies widely by app, Android version, device architecture, and graphics support. This design does not promise that arbitrary Windows programs will run.
