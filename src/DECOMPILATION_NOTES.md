# Decompiled Java sources

These files were recovered from `prestige-0.1.0.jar`, primarily with
Vineflower 1.11.1. `net/lenni0451/classtransform/mappings/impl/special/MetaTinyV2Mapper.java`
uses CFR 0.152 because Vineflower emitted invalid Java for that class. This is
decompiler output, not the original source, and may require cleanup.

The JAR uses Fabric intermediary names (for example, `net.minecraft.class_310`),
so this source tree is not standalone-compilable without the matching Fabric,
Minecraft, and other project dependencies.

Known unrecoverable parts:

- `dev/zprestige/prestige/render/MappedMeshBuilder.java`: `begin()` and
  `end()` are stripped stubs in the bytecode (`removed by Strip
  (unresolved ZKM reference)`).
- `dev/zprestige/prestige/Native.java`: methods are native-bridge placeholders;
  their implementations are not present as Java bytecode and may reside in the
  separate native library.

Nested and anonymous classes are represented in their enclosing `.java` files.
