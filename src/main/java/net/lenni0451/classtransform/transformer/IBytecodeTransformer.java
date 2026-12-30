package net.lenni0451.classtransform.transformer;

@FunctionalInterface
public interface IBytecodeTransformer {
   byte[] transform(String var1, byte[] var2, boolean var3);
}
