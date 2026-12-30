# Decompiled Java sources

The Java files were recovered from `artifacts/original/prestige-0.1.0.jar`,
primarily with Vineflower 1.11.1. CFR 0.152 output is used for
`dev/zprestige/prestige/client/Prestige.java` because Vineflower failed to
structure `init()`, and for
`net/lenni0451/classtransform/mappings/impl/special/MetaTinyV2Mapper.java`
because Vineflower emitted invalid Java. `dev/zprestige/prestige/render/DrawPipeline.java`
also uses CFR's simpler `try/finally` reconstruction; CFR warns that its
transformation may change behavior. This is decompiler output, not the original
source, and may require cleanup.

Minecraft API class, method, and field identifiers were mapped from the
intermediary namespace to the JAR's embedded `named` namespace. Ambiguous
member mappings, runtime strings, and comments were left unchanged. This
improves readability but does not restore original names or control flow.

The source tree is not a complete Gradle project. The JAR did not contain the
original build scripts or pinned dependency versions, and a syntax parse is not
a substitute for compiling and testing against the matching Fabric and
Minecraft dependencies.

Known unrecoverable parts:

- `src/main/java/dev/zprestige/prestige/render/MappedMeshBuilder.java`:
  `begin()` and
  `end()` are stripped stubs in the bytecode (`removed by Strip
  (unresolved ZKM reference)`).
- `src/main/java/dev/zprestige/prestige/Native.java`: methods are native-bridge
  placeholders; their implementations are not present as Java bytecode.

Nested and anonymous classes are represented in their enclosing `.java` files.
