Windows and Linux: configure the OS scheme handler to pass a single URL argument to the packaged executable. Linux launchers that do not forward arguments must pass it to surface.bin through a wrapper. Only process startup is supported. The scheme must match SURFACE_APP_ID.

Build with `cargo build --release --manifest-path native/windows/Cargo.toml`. Install the library in the SDK plugin cache for this target.
