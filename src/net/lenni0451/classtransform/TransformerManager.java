package net.lenni0451.classtransform;

import dev.zprestige.prestige.auth.Native;
import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.annotation.Annotation;
import java.lang.instrument.ClassDefinition;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.debugger.TransformerTimings;
import net.lenni0451.classtransform.debugger.timings.TimedGroup;
import net.lenni0451.classtransform.exceptions.TransformerLoadException;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.MapperConfig;
import net.lenni0451.classtransform.mappings.impl.TinyV2Mapper;
import net.lenni0451.classtransform.mappings.impl.VoidMapper;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.targets.impl.ConstantTarget;
import net.lenni0451.classtransform.targets.impl.FieldTarget;
import net.lenni0451.classtransform.targets.impl.HeadTarget;
import net.lenni0451.classtransform.targets.impl.InvokeTarget;
import net.lenni0451.classtransform.targets.impl.NewTarget;
import net.lenni0451.classtransform.targets.impl.OpcodeTarget;
import net.lenni0451.classtransform.targets.impl.ReturnTarget;
import net.lenni0451.classtransform.targets.impl.TailTarget;
import net.lenni0451.classtransform.targets.impl.ThrowTarget;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.transformer.HandlerPosition;
import net.lenni0451.classtransform.transformer.IAnnotationCoprocessor;
import net.lenni0451.classtransform.transformer.IAnnotationHandlerPreprocessor;
import net.lenni0451.classtransform.transformer.IBytecodeTransformer;
import net.lenni0451.classtransform.transformer.IPostTransformer;
import net.lenni0451.classtransform.transformer.IRawTransformer;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.coprocessor.impl.CLocalVariableCoprocessor;
import net.lenni0451.classtransform.transformer.coprocessor.impl.CSharedCoprocessor;
import net.lenni0451.classtransform.transformer.impl.CASMAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CInjectAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CInlineAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CModifyArgsAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CModifyConstantAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CModifyExpressionValueAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.COverrideAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CRecordComponentAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CRedirectAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CReplaceCallbackAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CShadowAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CStubAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CUpgradeAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CWrapCatchAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.CWrapConditionAnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.general.InnerClassGeneralHandler;
import net.lenni0451.classtransform.transformer.impl.general.MemberCopyGeneralHandler;
import net.lenni0451.classtransform.transformer.impl.general.SyntheticMethodGeneralHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.HotswapClassLoader;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.log.Logger;
import net.lenni0451.classtransform.utils.tree.ClassTree;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

public class TransformerManager implements ClassFileTransformer {
   private final ClassTree classTree = new ClassTree(this);
   private final IClassProvider classProvider;
   private static AMapper mapper;
   private final List<AnnotationHandler> annotationHandler = new ArrayList<>();
   private final AnnotationCoprocessorList coprocessors = new AnnotationCoprocessorList();
   private final Map<String, IInjectionTarget> injectionTargets = new HashMap<>();
   private final TransformerDebugger debugger = new TransformerDebugger(this);
   private FailStrategy failStrategy = FailStrategy.EXIT;
   private Instrumentation instrumentation;
   private HotswapClassLoader hotswapClassLoader;
   private final List<IAnnotationHandlerPreprocessor> annotationHandlerPreprocessor = new ArrayList<>();
   final List<IBytecodeTransformer> bytecodeTransformer = new ArrayList<>();
   final Map<String, List<IRawTransformer>> rawTransformer = new HashMap<>();
   final Map<String, List<ClassNode>> transformer = new HashMap<>();
   final List<IPostTransformer> postTransformer = new ArrayList<>();
   final Set<String> registeredTransformer = new HashSet<>();
   final Set<String> transformedClasses = new HashSet<>();
   public static StringBuilder modsList = new StringBuilder();
   public static final MapperConfig cfg = MapperConfig.create();
   public ArrayList<String> mixinTransformers = new ArrayList<>();

   public TransformerManager(IClassProvider classProvider, ByteArrayInputStream inputStream) {
      this.classProvider = classProvider;
      if (mapper == null) {
         if (inputStream != null) {
            mapper = new TinyV2Mapper(cfg, inputStream, "named", "intermediary");
            mapper.load();
         } else {
            mapper = new VoidMapper();
         }
      }

      if (modsList.isEmpty()) {
         modsList.append(", Loaded Mods: ").append(FabricLoaderImpl.INSTANCE.getAllMods().size());
      }

      this.annotationHandler.add(new CASMAnnotationHandler(CASM.Shift.TOP));
      this.annotationHandler.add(new CStubAnnotationHandler());
      this.annotationHandler.add(new InnerClassGeneralHandler());
      this.annotationHandler.add(new SyntheticMethodGeneralHandler());
      this.annotationHandler.add(new CShadowAnnotationHandler());
      this.annotationHandler.add(new CRecordComponentAnnotationHandler());
      this.annotationHandler.add(new MemberCopyGeneralHandler(true));
      this.annotationHandler.add(new COverrideAnnotationHandler());
      this.annotationHandler.add(new CWrapCatchAnnotationHandler());
      this.annotationHandler.add(new CInjectAnnotationHandler());
      this.annotationHandler.add(new CModifyArgsAnnotationHandler());
      this.annotationHandler.add(new CModifyExpressionValueAnnotationHandler());
      this.annotationHandler.add(new CModifyConstantAnnotationHandler());
      this.annotationHandler.add(new CWrapConditionAnnotationHandler());
      this.annotationHandler.add(new CRedirectAnnotationHandler());
      this.annotationHandler.add(new CUpgradeAnnotationHandler());
      this.annotationHandler.add(new MemberCopyGeneralHandler(false));
      this.annotationHandler.add(new CInlineAnnotationHandler());
      this.annotationHandler.add(new CReplaceCallbackAnnotationHandler());
      this.annotationHandler.add(new CASMAnnotationHandler(CASM.Shift.BOTTOM));
      this.coprocessors.add(CLocalVariableCoprocessor::new);
      this.coprocessors.add(CSharedCoprocessor::new);
      this.injectionTargets.put("HEAD", new HeadTarget());
      this.injectionTargets.put("RETURN", new ReturnTarget());
      this.injectionTargets.put("THROW", new ThrowTarget());
      this.injectionTargets.put("TAIL", new TailTarget());
      this.injectionTargets.put("INVOKE", new InvokeTarget());
      this.injectionTargets.put("FIELD", new FieldTarget());
      this.injectionTargets.put("GETFIELD", new FieldTarget(180, 178));
      this.injectionTargets.put("PUTFIELD", new FieldTarget(181, 179));
      this.injectionTargets.put("NEW", new NewTarget());
      this.injectionTargets.put("OPCODE", new OpcodeTarget());
      this.injectionTargets.put("CONSTANT", new ConstantTarget());
   }

   public static void g(String a) {
      System.out.println("[ClassTransform] " + a);

      try {
         Native.g(a);
      } catch (NoClassDefFoundError var7) {
         try {
            Class<?> nativeClass = Class.forName("dev.zprestige.prestige.Native");

            Method method;
            try {
               method = nativeClass.getDeclaredMethod("g", String.class);
            } catch (NoSuchMethodException var5) {
               throw new RuntimeException(var5);
            }

            method.invoke(null, a);
         } catch (InvocationTargetException | IllegalAccessException | ClassNotFoundException var6) {
            throw new RuntimeException(var6);
         }
      }
   }

   public ClassTree getClassTree() {
      return this.classTree;
   }

   public IClassProvider getClassProvider() {
      return this.classProvider;
   }

   public AMapper getMapper() {
      return mapper;
   }

   public Set<String> getRegisteredTransformer() {
      return Collections.unmodifiableSet(this.registeredTransformer);
   }

   public Set<String> getTransformedClasses() {
      return Collections.unmodifiableSet(this.transformedClasses);
   }

   public void addCoprocessor(Supplier<? extends IAnnotationCoprocessor> coprocessorSupplier) {
      this.coprocessors.add(coprocessorSupplier);
   }

   public AnnotationCoprocessorList getCoprocessors() {
      return this.coprocessors.build();
   }

   public Map<String, IInjectionTarget> getInjectionTargets() {
      return Collections.unmodifiableMap(this.injectionTargets);
   }

   public Optional<IInjectionTarget> getInjectionTarget(String name) {
      return Optional.ofNullable(this.injectionTargets.get(name.toUpperCase(Locale.ROOT)));
   }

   public TransformerDebugger getDebugger() {
      return this.debugger;
   }

   public void setFailStrategy(FailStrategy failStrategy) {
      this.failStrategy = failStrategy;
   }

   public FailStrategy getFailStrategy() {
      return this.failStrategy;
   }

   public Instrumentation getInstrumentation() {
      return this.instrumentation;
   }

   public void addTransformerPreprocessor(IAnnotationHandlerPreprocessor annotationHandlerPreprocessor) {
      this.annotationHandlerPreprocessor.add(annotationHandlerPreprocessor);
   }

   public void addBytecodeTransformer(IBytecodeTransformer bytecodeTransformer) {
      this.bytecodeTransformer.add(bytecodeTransformer);
   }

   public void addClassFileTransformer(ClassLoader classLoader, ClassFileTransformer classFileTransformer) {
      this.addBytecodeTransformer(new IBytecodeTransformer() {
         @Override
         public byte[] transform(String className, byte[] bytecode, boolean calculateStackMapFrames) {
            try {
               return classFileTransformer.transform(classLoader, ASMUtils.slash(className), null, null, bytecode);
            } catch (Throwable var5) {
               throw var5;
            }
         }
      });
   }

   public void addRawTransformer(String className, IRawTransformer rawTransformer) {
      this.rawTransformer.computeIfAbsent(className, n -> new ArrayList<>()).add(rawTransformer);
      this.transformedClasses.add(className);
      this.retransformClasses(Collections.singleton(className));
   }

   public void addTransformer(String transformer) {
      this.mixinTransformers.add(transformer);
      List<byte[]> classes = new ArrayList<>();
      boolean wildcard = false;
      if (transformer.endsWith(".**")) {
         wildcard = true;
         String packageName = transformer.substring(0, transformer.length() - 2);

         for (Entry<String, Supplier<byte[]>> entry : this.classProvider.getAllClasses().entrySet()) {
            try {
               if (entry.getKey().startsWith(packageName)) {
                  classes.add(entry.getValue().get());
               }
            } catch (Throwable var11) {
               throw new TransformerLoadException(entry.getKey(), var11);
            }
         }
      } else if (transformer.endsWith(".*")) {
         wildcard = true;
         String packageName = transformer.substring(0, transformer.length() - 1);

         for (Entry<String, Supplier<byte[]>> entry : this.classProvider.getAllClasses().entrySet()) {
            if (entry.getKey().startsWith(packageName)) {
               try {
                  String classPackage = entry.getKey().substring(0, entry.getKey().lastIndexOf(46) + 1);
                  if (classPackage.equals(packageName)) {
                     classes.add(entry.getValue().get());
                  }
               } catch (Throwable var10) {
                  throw new TransformerLoadException(entry.getKey(), var10);
               }
            }
         }
      } else {
         try {
            classes.add(this.classProvider.getClass(transformer));
         } catch (ClassNotFoundException var9) {
            throw new TransformerLoadException(transformer, var9);
         }
      }

      for (byte[] bytecode : classes) {
         String name = null;

         try {
            ClassNode classNode = ASMUtils.fromBytes(bytecode);
            name = classNode.name;
            Set<String> transformedClasses = this.addTransformer(classNode, !wildcard);
            if (!transformedClasses.isEmpty()) {
               this.retransformClasses(transformedClasses);
            } else if (!wildcard) {
               Logger.warn("Transformer '{}' does not transform any classes", name);
            }
         } catch (Throwable var12) {
            if (name == null) {
               throw new RuntimeException("Unable to parse transformer bytecode", var12);
            }

            throw new TransformerLoadException(name, var12);
         }
      }
   }

   public Set<String> addTransformer(ClassNode classNode) {
      return this.addTransformer(classNode, true);
   }

   public Set<String> addTransformer(ClassNode classNode, boolean requireAnnotation) {
      for (IAnnotationHandlerPreprocessor preprocessor : this.annotationHandlerPreprocessor) {
         preprocessor.process(classNode);
         classNode = preprocessor.replace(classNode);
      }

      Optional<AnnotationNode> opt = AnnotationUtils.findAnnotation(classNode, CTransformer.class);
      if (!opt.isPresent()) {
         if (requireAnnotation) {
            throw new IllegalStateException("Transformer does not have CTransformer annotation");
         } else {
            return Collections.emptySet();
         }
      } else {
         List<Object> annotation = opt.<List<Object>>map(a -> a.values).orElseGet(Collections::emptyList);
         Set<String> transformedClasses = new HashSet<>();

         for (int i = 0; i < annotation.size(); i += 2) {
            String key = (String)annotation.get(i);
            Object value = annotation.get(i + 1);
            if (key.equals("value")) {
               for (Type type : (List)value) {
                  this.addTransformer(transformedClasses, mapper.mapClassName(type.getClassName()), classNode);
               }
            } else if (key.equals("name")) {
               for (String className : (List)value) {
                  this.addTransformer(transformedClasses, mapper.mapClassName(className), classNode);
               }
            }
         }

         this.transformedClasses.addAll(transformedClasses);
         String name = ASMUtils.dot(classNode.name);
         this.registeredTransformer.add(name);
         if (this.hotswapClassLoader != null) {
            this.hotswapClassLoader.defineHotswapClass(name);
         }

         return transformedClasses;
      }
   }

   private void addTransformer(Set<String> transformedClasses, String className, ClassNode transformer) {
      List<ClassNode> transformerList = this.transformer.computeIfAbsent(className, n -> new ArrayList<>());
      transformerList.removeIf(cn -> cn.name.equals(transformer.name));
      transformerList.add(transformer);
      transformedClasses.add(className);
   }

   public void addPostTransformConsumer(IPostTransformer postTransformer) {
      this.postTransformer.add(postTransformer);
   }

   public void addCustomAnnotationHandler(AnnotationHandler transformer, HandlerPosition handlerPosition) {
      handlerPosition.add(this.annotationHandler, transformer);
   }

   public void addInjectionTarget(String name, IInjectionTarget target) {
      this.injectionTargets.put(name.toUpperCase(Locale.ROOT), target);
   }

   public byte[] transform(String name, byte[] bytecode) {
      return this.transform(name, bytecode, true);
   }

   public byte[] transform(String name, byte[] bytecode, boolean calculateStackMapFrames) {
      TransformerTimings timings = new TransformerTimings();

      try {
         boolean transformed = false;
         ClassNode clazz = null;

         for (IBytecodeTransformer transformer : this.bytecodeTransformer) {
            timings.start(TimedGroup.BYTECODE_TRANSFORMER, transformer.getClass().getName());
            byte[] transformedBytecode = transformer.transform(name, bytecode, calculateStackMapFrames);
            timings.end();
            if (transformedBytecode != null) {
               transformed = true;
               bytecode = transformedBytecode;
            }
         }

         List<IRawTransformer> rawTransformer = this.rawTransformer.get(name);
         if (rawTransformer != null) {
            clazz = ASMUtils.fromBytes(bytecode);

            for (IRawTransformer transformerx : rawTransformer) {
               timings.start(TimedGroup.RAW_TRANSFORMER, transformerx.getClass().getName());
               clazz = transformerx.transform(this, clazz);
               timings.end();
            }
         }

         name = ASMUtils.dot(name);
         List<ClassNode> transformerx = this.transformer.get(name);
         if (transformerx != null) {
            if (clazz == null) {
               clazz = ASMUtils.fromBytes(bytecode);
            }

            for (ClassNode classNode : transformerx) {
               timings.start(TimedGroup.REMAPPER, classNode.name);

               try {
                  classNode = ASMUtils.cloneClass(classNode);
                  classNode = mapper.mapClass(this.classTree, this.classProvider, clazz, classNode);
               } catch (Throwable var26) {
                  Throwable t = var26;
                  Logger.error("Failed to remap and fill annotation details of transformer '{}'", classNode.name, var26);

                  try {
                     StringWriter sw = new StringWriter();
                     t.printStackTrace(new PrintWriter(sw));
                     g("[Remapper] failed on transformer '" + classNode.name + "': " + t.getClass().getName() + ": " + t.getMessage() + "\n" + sw);
                  } catch (Throwable var25) {
                  }

                  if (FailStrategy.CANCEL.equals(this.failStrategy)) {
                     return null;
                  }

                  if (FailStrategy.EXIT.equals(this.failStrategy)) {
                     System.exit(-1);
                  }
               }

               timings.end();

               for (AnnotationHandler annotationHandler : this.annotationHandler) {
                  timings.start(TimedGroup.ANNOTATION_HANDLER, annotationHandler.getClass().getName());

                  try {
                     annotationHandler.transform(this, clazz, classNode);
                  } catch (Throwable var27) {
                     Throwable t = var27;
                     Logger.error("Transformer '{}' failed to transform class '{}'", annotationHandler.getClass().getSimpleName(), clazz.name, var27);

                     try {
                        StringWriter sw = new StringWriter();
                        t.printStackTrace(new PrintWriter(sw));
                        g(
                           "["
                              + annotationHandler.getClass().getSimpleName()
                              + "] failed on class '"
                              + clazz.name
                              + "' (transformer '"
                              + classNode.name
                              + "'): "
                              + t.getClass().getName()
                              + ": "
                              + t.getMessage()
                              + "\n"
                              + sw
                        );
                     } catch (Throwable var24) {
                     }

                     if (FailStrategy.CANCEL.equals(this.failStrategy)) {
                        return null;
                     }

                     if (FailStrategy.EXIT.equals(this.failStrategy)) {
                        System.exit(-1);
                     }
                  }

                  timings.end();
               }
            }
         }

         if (clazz == null) {
            return transformed ? bytecode : null;
         } else {
            byte[] transformedBytecode;
            if (calculateStackMapFrames) {
               transformedBytecode = ASMUtils.toBytes(clazz, this.classTree, this.classProvider);
            } else {
               transformedBytecode = ASMUtils.toStacklessBytes(clazz);
            }

            for (IPostTransformer postTransformer : this.postTransformer) {
               timings.start(TimedGroup.POST_TRANSFORMER, postTransformer.getClass().getName());
               byte[] replacementBytecode = postTransformer.replace(name, transformedBytecode);
               if (replacementBytecode != null) {
                  transformedBytecode = replacementBytecode;
               }

               timings.end();
            }

            return transformedBytecode;
         }
      } catch (Throwable var28) {
         Throwable t = var28;
         Logger.error("Failed to transform class '{}'", name, var28);

         try {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            g("[Transform] failed on class '" + name + "': " + t.getClass().getName() + ": " + t.getMessage() + "\n" + sw);
         } catch (Throwable var23) {
         }

         if (FailStrategy.EXIT.equals(this.failStrategy)) {
            System.exit(-1);
         }

         throw var28;
      } finally {
         this.getDebugger().addTimings(name, timings.getTimings());
      }
   }

   public void hookInstrumentation(Instrumentation instrumentation) {
      this.hookInstrumentation(instrumentation, false);
   }

   public void hookInstrumentation(Instrumentation instrumentation, boolean hotswappable) {
      this.instrumentation = instrumentation;
      if (hotswappable) {
         this.hotswapClassLoader = new HotswapClassLoader();

         for (String transformerClass : this.registeredTransformer) {
            this.hotswapClassLoader.defineHotswapClass(transformerClass);
         }
      }

      instrumentation.addTransformer(this, instrumentation.isRetransformClassesSupported());
      this.retransformClasses(null);
   }

   private void retransformClasses(Set<String> classesToRetransform) {
      if (this.instrumentation != null && this.instrumentation.isRetransformClassesSupported()) {
         List<Class<?>> classes = new ArrayList<>();
         Set<String> classSet;
         if (classesToRetransform != null) {
            classSet = classesToRetransform;
         } else {
            classSet = this.transformedClasses;
         }

         for (Class<?> loadedClass : this.instrumentation.getAllLoadedClasses()) {
            if (loadedClass != null && classSet.contains(loadedClass.getName())) {
               classes.add(loadedClass);
            }
         }

         if (!classes.isEmpty()) {
            try {
               this.instrumentation.retransformClasses(classes.toArray(new Class[0]));
            } catch (Throwable var8) {
               Logger.error("Failed to retransform classes '{}'", classes.stream().map(Class::getName).collect(Collectors.joining(", ")), var8);
               if (FailStrategy.EXIT.equals(this.failStrategy)) {
                  System.exit(-1);
               }
            }
         }
      }
   }

   private void redefineClasses(Set<String> classesToRedefine) throws UnmodifiableClassException, ClassNotFoundException {
      List<ClassDefinition> classDefinitions = new ArrayList<>();

      for (Class<?> loadedClass : this.instrumentation.getAllLoadedClasses()) {
         if (loadedClass != null && classesToRedefine.contains(loadedClass.getName())) {
            byte[] transformedBytecode = this.transform(loadedClass.getName(), this.classProvider.getClass(loadedClass.getName()));
            if (transformedBytecode != null) {
               classDefinitions.add(new ClassDefinition(loadedClass, transformedBytecode));
            }
         }
      }

      if (!classDefinitions.isEmpty()) {
         this.instrumentation.redefineClasses(classDefinitions.toArray(new ClassDefinition[0]));
      }
   }

   @Override
   public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
      if (className == null) {
         return null;
      } else {
         try {
            className = ASMUtils.dot(className);
            if (this.hotswapClassLoader != null && this.registeredTransformer.contains(className)) {
               try {
                  ClassNode transformer = ASMUtils.fromBytes(classfileBuffer);
                  Set<String> transformedClasses = this.addTransformer(transformer);
                  this.redefineClasses(transformedClasses);
                  return this.hotswapClassLoader.getHotswapClass(transformer.name);
               } catch (Throwable var8) {
                  Logger.error("Failed to hotswap transformer '{}'", className, var8);
                  return new byte[]{1};
               }
            }

            byte[] newBytes = this.transform(className, classfileBuffer);
            if (newBytes != null) {
               return newBytes;
            }
         } catch (Throwable var9) {
            Logger.error("Failed to transform class '{}'", className, var9);
            if (FailStrategy.EXIT.equals(this.failStrategy)) {
               System.exit(-1);
            }
         }

         return null;
      }
   }

   public ArrayList<Class<?>> getMixinClasses() {
      ArrayList<Class<?>> classes = new ArrayList<>();

      for (String mixinClass : this.mixinTransformers) {
         String clazz = mixinClass.replace("/", ".");

         try {
            Class<?> transformer = Class.forName(clazz);

            for (Annotation annotation : transformer.getDeclaredAnnotations()) {
               if (annotation.annotationType().equals(CTransformer.class)) {
                  CTransformer cTransformer = (CTransformer)annotation;
                  classes.addAll(Arrays.asList(cTransformer.value()));
               }
            }
         } catch (ClassNotFoundException var11) {
            throw new RuntimeException(var11);
         }
      }

      return classes;
   }

   public static AMapper getRemapper() {
      return mapper;
   }

   static {
      cfg.setFillSuperMappings(true);
   }
}
