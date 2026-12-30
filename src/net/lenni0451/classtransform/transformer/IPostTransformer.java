package net.lenni0451.classtransform.transformer;

@FunctionalInterface
public interface IPostTransformer {
   void transform(String var1, byte[] var2);

   default byte[] replace(String className, byte[] bytecode) {
      this.transform(className, bytecode);
      return null;
   }
}
