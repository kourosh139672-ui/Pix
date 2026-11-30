# PixPC S100 Windows App Runtime Integration

PixPC is an Android desktop-style app. Android devices already run on the Linux kernel; PixPC does not boot another Linux or Windows kernel.

## Current integration
- PC Systems provides a Windows .EXE/.MSI document picker.
- MainActivity receives the selected content URI and opens Android's share chooser with read access.
- If a compatible, separately installed runtime app accepts the shared file, Android can hand the file off to it.
- `WindowsRuntimeManager` is the Android-side picker entry point.

## Important limitation
This is an external handoff bridge, not an embedded Wine/Box64 runtime. PixPC does not currently execute Windows binaries itself. A real bundled runtime would require native Wine/Box64 builds, graphics/audio/input integration, Android process and executable restrictions review, and device testing.

## Linux base
Android uses the Linux kernel underneath. PixPC does not need to boot a separate Linux kernel for this design.

## Planned milestones
1. Establish a supported runtime integration and licensing review.
2. Integrate native runtime binaries for supported Android ABI(s), if feasible.
3. Build window rendering, keyboard/mouse mapping, audio, and lifecycle integration.
4. Test on-device and document app compatibility.
