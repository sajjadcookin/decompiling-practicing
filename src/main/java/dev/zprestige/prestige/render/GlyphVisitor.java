package dev.zprestige.prestige.render;

import dev.zprestige.prestige.config.MsdfGlyph;

@FunctionalInterface
public interface GlyphVisitor {
   boolean visit(int var1, MsdfGlyph var2);
}
