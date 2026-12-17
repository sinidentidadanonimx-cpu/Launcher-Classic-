# Classic Launcher for BlackBerry 10

This is a separate native Cascades application. It does not use Android's
PackageManager and does not inspect private system or application directories.

The launcher queries the BlackBerry Invocation Framework for application
targets that advertise `bb.action.OPEN`. Results depend on the target filters
registered by each installed app; this is not a guaranteed inventory of every
installed BAR application. Targets can also be added by ID and are saved in
the app's settings.

## Build

Open `ClassicLauncher.pro` with BlackBerry Native SDK 10.3.1 / Momentics and
build for the `Device-Release` or `Device-Debug` configuration. Package
`bar-descriptor.xml` together with the generated `armle-v7/ClassicLauncher`
executable and `assets/`.

GitHub Actions has a manual `Build native BB10 BAR` workflow. To use it, set
the repository Actions variable `BB10_SDK_IMAGE` to a Docker image that
contains the **authorized** BlackBerry Native SDK 10.3.1.995 and its
`/root/bbndk/bbndk-env_10_3_1_995.sh` environment script. The workflow compiles
and packages an unsigned development-mode BAR as an Actions artifact; it does
not download or redistribute the proprietary SDK.

The Native SDK and a BB10 device/emulator are required to compile, install and
verify this project. The Android project at the repository root remains
separate.
