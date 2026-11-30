# PixPC S100 Windows App Runtime

PixPC is an Android desktop-style app. Android devices already run on the Linux kernel; PixPC does not boot another Linux or Windows kernel.

## Current wiring
- PC Systems opens a Windows app file picker for EXE/MSI files.
- `WindowsRuntimeManager` is the Android-side entry point for runtime integration.
- This is a launcher scaffold only. It does not execute selected files yet.

## Runtime target
A compatible user-space stack (Wine plus a suitable CPU translation layer when needed and graphics/audio/input integration) would need to be built and packaged for supported Android ABI(s), then invoked through JNI or a carefully isolated runtime process. Compatibility varies by app, device, and architecture.

## Milestones
1. Add a packaged native runtime for a supported ABI and licensing review.
2. Connect selected document URI access to the runtime's file staging/access layer.
3. Implement window rendering, keyboard/mouse mapping, audio, and lifecycle.
4. Add diagnostics and app compatibility checks.

No Windows VM or full OS image is planned in this approach.
