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

The Gradle project setup and dependency versions are reconstructed because the
JAR did not contain its original build scripts or lockfiles. A successful
compile would not by itself verify behavior against the original mod.

Known unrecoverable parts:

- `src/main/java/dev/zprestige/prestige/render/MappedMeshBuilder.java`:
  `begin()` and
  `end()` are stripped stubs in the bytecode (`removed by Strip
  (unresolved ZKM reference)`).
- `src/main/java/dev/zprestige/prestige/Native.java`: methods are native-bridge
  placeholders; their implementations are not present as Java bytecode.

Nested and anonymous classes are represented in their enclosing `.java` files.
