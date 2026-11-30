# PixPC S100 architecture

PixPC is a desktop-style Android app. Android runs on the Linux kernel; PixPC does not install a separate Linux OS.

The planned Windows app feature is a user-space compatibility runtime, not a virtual machine:
Android/Linux host -> compatibility runtime -> graphics/input/audio bridge -> PixPC window.

The runtime is currently an interface-only scaffold. No Windows program execution is implemented.
