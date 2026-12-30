# Prestige recovered source

This repository contains a review-oriented source reconstruction of a
client-side Fabric mod for Minecraft 1.21.11. It is not the original source
project and is not currently a verified build.

## Project layout

- `src/main/java/dev/zprestige/prestige/` — mod-specific Java code.
- `src/main/java/imgui/` — bundled ImGui Java bindings.
- `src/main/java/net/lenni0451/classtransform/` — bundled class-transform
  library.
- `src/main/resources/` — Fabric metadata, mixin configuration, access widener,
  UI assets, shaders, engine mappings, and other packaged resources.
- `artifacts/original/` — the original JAR, native library, and injector.
- `docs/DECOMPILATION_NOTES.md` — decompiler and recovery limitations.

Minecraft API identifiers in the Java sources were mapped from the JAR's
intermediary namespace to its embedded `named` namespace to make the code
easier to read. Runtime strings and comments were left unchanged.

The project includes a best-effort Gradle build setup. Run `./gradlew build`
with JDK 21 or newer. The original JAR did not include its build scripts or
dependency lockfiles, so the selected mappings and dependency versions are
reconstructed, not guaranteed to match the original build. The recovered tree
also contains stripped Java method bodies and native-backed behavior; see the
decompilation notes before attempting to run it.
