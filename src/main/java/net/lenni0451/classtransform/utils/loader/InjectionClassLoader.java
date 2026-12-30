package net.lenni0451.classtransform.utils.loader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.security.CodeSigner;
import java.security.CodeSource;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.Attributes.Name;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.IOSupplier;
import net.lenni0451.classtransform.utils.tree.IClassProvider;

public class InjectionClassLoader extends URLClassLoader {
   private final TransformerManager transformerManager;
   private final ClassLoader parent;
   private final Set<String> protectedPackages = new HashSet<>();
   private final Set<String> protectionExceptions = new HashSet<>();
   private final Map<String, byte[]> runtimeResources = new HashMap<>();
   private EnumLoaderPriority priority = EnumLoaderPriority.CUSTOM_FIRST;

   public InjectionClassLoader(TransformerManager transformerManager, URL... urls) {
      this(transformerManager, InjectionClassLoader.class.getClassLoader(), urls);
   }

   public InjectionClassLoader(TransformerManager transformerManager, ClassLoader parent, URL... urls) {
      super(urls, null);
      this.transformerManager = transformerManager;
      this.parent = parent;
      this.protectedPackages.add("java.");
      this.protectedPackages.add("javax.");
      this.protectedPackages.add("sun.");
      this.protectedPackages.add("com.sun.");
      this.protectedPackages.add("jdk.");
      this.protectedPackages.add("net.lenni0451.classtransform.");
      this.protectedPackages.add("org.objectweb.asm.");
      this.protectionExceptions.add("com.sun.jna.");
   }

   @Override
   protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
      synchronized (this.getClassLoadingLock(name)) {
         Class<?> loadedClass = this.findLoadedClass(name);
         if (this.priority.equals(EnumLoaderPriority.PARENT_FIRST)) {
            if (loadedClass == null) {
               try {
                  loadedClass = this.parent.loadClass(name);
               } catch (ClassNotFoundException var7) {
               }

               if (loadedClass == null) {
                  loadedClass = this.findClass(name);
               }
            }
         } else if (loadedClass == null) {
            try {
               loadedClass = this.findClass(name);
            } catch (ClassNotFoundException var8) {
               if (this.parent == null) {
                  throw var8;
               }
            }

            if (loadedClass == null) {
               loadedClass = this.parent.loadClass(name);
            }
         }

         if (resolve) {
            this.resolveClass(loadedClass);
         }

         return loadedClass;
      }
   }

   @Override
   protected Class<?> findClass(String name) throws ClassNotFoundException {
      if (this.isProtected(name)) {
         if (this.priority.equals(EnumLoaderPriority.PARENT_FIRST)) {
            return this.parent.loadClass(name);
         } else {
            throw new ClassNotFoundException(name);
         }
      } else {
         try {
            URLConnection connection = this.getClassConnection(name);
            URL url = connection == null ? null : connection.getURL();
            byte[] classBytes = this.getClassBytes(name);
            CodeSigner[] codeSigner = null;
            String packageName;
            if (name.contains(".")) {
               packageName = name.substring(0, name.lastIndexOf(46));
            } else {
               packageName = "";
            }

            if (connection instanceof JarURLConnection jarConnection) {
               JarFile jarFile = jarConnection.getJarFile();
               url = jarConnection.getJarFileURL();
               if (jarFile != null && jarFile.getManifest() != null) {
                  Manifest manifest = jarFile.getManifest();
                  JarEntry entry = jarFile.getJarEntry(ASMUtils.slash(name) + ".class");
                  if (entry != null) {
                     codeSigner = entry.getCodeSigners();
                  }

                  Package pkg = this.getPackage(packageName);
                  if (pkg == null) {
                     this.definePackage(packageName, manifest, jarConnection.getJarFileURL());
                  } else {
                     if (pkg.isSealed() && !pkg.isSealed(jarConnection.getJarFileURL())) {
                        throw new SecurityException("sealing violation: package " + packageName + " is sealed");
                     }

                     if (this.isSealed(packageName, manifest)) {
                        throw new SecurityException("sealing violation: can't seal package " + packageName + ": already loaded");
                     }
                  }
               }
            } else {
               Package pkg = this.getPackage(packageName);
               if (pkg == null) {
                  this.definePackage(packageName, null, null, null, null, null, null, null);
               } else if (pkg.isSealed()) {
                  throw new SecurityException("sealing violation: package " + packageName + " is sealed");
               }
            }

            byte[] transformedClassBytes = this.transformerManager.transform(name, classBytes);
            if (transformedClassBytes != null) {
               classBytes = transformedClassBytes;
            }

            CodeSource codeSource = null;
            if (connection != null) {
               codeSource = new CodeSource(url, codeSigner);
            }

            return this.defineClass(name, classBytes, 0, classBytes.length, codeSource);
         } catch (ClassNotFoundException | SecurityException | ClassFormatError | IndexOutOfBoundsException var12) {
            throw var12;
         } catch (Throwable var13) {
            throw new ClassNotFoundException(name, var13);
         }
      }
   }

   private URLConnection getClassConnection(String className) throws IOException {
      URL url = this.findResource(ASMUtils.slash(className) + ".class");
      if (url != null) {
         if ("jar".equalsIgnoreCase(url.getProtocol()) && url.getRef() == null) {
            url = new URL(url.getProtocol(), url.getHost(), url.getPort(), url.getFile() + "#runtime");
         }

         return url.openConnection();
      } else {
         return null;
      }
   }

   private byte[] getClassBytes(String name) throws ClassNotFoundException, IOException {
      InputStream classStream = this.getResourceAsStream(ASMUtils.slash(name) + ".class");
      if (classStream == null) {
         throw new ClassNotFoundException(name);
      } else {
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         byte[] buf = new byte[1024];

         int len;
         while ((len = classStream.read(buf)) != -1) {
            baos.write(buf, 0, len);
         }

         classStream.close();
         return baos.toByteArray();
      }
   }

   private boolean isSealed(String path, Manifest manifest) {
      Attributes attributes = manifest.getAttributes(path);
      String sealed = null;
      if (attributes != null) {
         sealed = attributes.getValue(Name.SEALED);
      }

      if (sealed == null) {
         attributes = manifest.getMainAttributes();
         if (attributes != null) {
            sealed = attributes.getValue(Name.SEALED);
         }
      }

      return "true".equalsIgnoreCase(sealed);
   }

   @Override
   public URL getResource(String name) {
      IOSupplier<URL> parentSupplier = () -> this.parent.getResource(name);
      IOSupplier<URL> runtimeSupplier = () -> this.runtimeResources.containsKey(name)
         ? BytesURLStreamHandler.createURL(name, this.runtimeResources.get(name))
         : null;
      IOSupplier<URL> superSupplier = () -> super.getResource(name);
      if (name.endsWith(".class")) {
         return this.getFirst(Objects::nonNull, runtimeSupplier, superSupplier);
      } else {
         return this.priority.equals(EnumLoaderPriority.PARENT_FIRST)
            ? this.getFirst(Objects::nonNull, parentSupplier, runtimeSupplier, superSupplier)
            : this.getFirst(Objects::nonNull, runtimeSupplier, superSupplier, parentSupplier);
      }
   }

   @Override
   public URL findResource(String name) {
      IOSupplier<URL> parentSupplier = () -> this.parent.getResource(name);
      IOSupplier<URL> runtimeSupplier = () -> this.runtimeResources.containsKey(name)
         ? BytesURLStreamHandler.createURL(name, this.runtimeResources.get(name))
         : null;
      IOSupplier<URL> superSupplier = () -> super.findResource(name);
      if (name.endsWith(".class")) {
         return this.getFirst(Objects::nonNull, runtimeSupplier, superSupplier);
      } else {
         return this.priority.equals(EnumLoaderPriority.PARENT_FIRST)
            ? this.getFirst(Objects::nonNull, parentSupplier, runtimeSupplier, superSupplier)
            : this.getFirst(Objects::nonNull, runtimeSupplier, superSupplier, parentSupplier);
      }
   }

   @Override
   public Enumeration<URL> findResources(String name) {
      IOSupplier<Enumeration<URL>> parentSupplier = () -> this.parent.getResources(name);
      IOSupplier<Enumeration<URL>> runtimeSupplier = () -> (Enumeration<URL>)(this.runtimeResources.containsKey(name)
         ? new URLEnumeration(BytesURLStreamHandler.createURL(name, this.runtimeResources.get(name)))
         : Collections.emptyEnumeration());
      IOSupplier<Enumeration<URL>> superSupplier = () -> super.findResources(name);
      if (name.endsWith(".class")) {
         return this.getFirst(Enumeration::hasMoreElements, runtimeSupplier, superSupplier);
      } else {
         return this.priority.equals(EnumLoaderPriority.PARENT_FIRST)
            ? this.getFirst(Enumeration::hasMoreElements, parentSupplier, runtimeSupplier, superSupplier)
            : this.getFirst(Enumeration::hasMoreElements, runtimeSupplier, superSupplier, parentSupplier);
      }
   }

   @SafeVarargs
   private final <T> T getFirst(Predicate<T> predicate, IOSupplier<T>... suppliers) {
      try {
         T value = null;

         for (IOSupplier<T> supplier : suppliers) {
            value = supplier.get();
            if (predicate.test(value)) {
               return value;
            }
         }

         return value;
      } catch (Throwable var8) {
         throw var8;
      }
   }

   public boolean isProtected(String className) {
      for (String protectedPackage : this.protectedPackages) {
         if (className.startsWith(protectedPackage)) {
            for (String protectionException : this.protectionExceptions) {
               if (className.startsWith(protectionException)) {
                  return false;
               }
            }

            return true;
         }
      }

      return false;
   }

   public void addProtectedPackage(String protectedPackage) {
      this.protectedPackages.add(protectedPackage);
   }

   public void addProtectionException(String protectionException) {
      this.protectionExceptions.add(protectionException);
   }

   public TransformerManager getTransformerManager() {
      return this.transformerManager;
   }

   @Override
   public void addURL(URL url) {
      super.addURL(url);
   }

   public void addRuntimeResource(String path, byte[] data) {
      this.runtimeResources.put(path, data);
   }

   public void copyResource(ClassLoader classLoader, String path) {
      try {
         InputStream is = classLoader.getResourceAsStream(path);

         try {
            if (is == null) {
               throw new IllegalArgumentException("Resource not found: " + path);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];

            int len;
            while ((len = is.read(buf)) != -1) {
               baos.write(buf, 0, len);
            }

            this.addRuntimeResource(path, baos.toByteArray());
         } catch (Throwable var8) {
            if (is != null) {
               try {
                  is.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         is.close();
      } catch (IOException var9) {
         throw new IllegalArgumentException("Resource not found: " + path);
      }
   }

   public void copyClass(IClassProvider classProvider, String className) {
      try {
         byte[] classBytes = classProvider.getClass(className);
         this.addRuntimeResource(ASMUtils.slash(className) + ".class", classBytes);
      } catch (Throwable var4) {
         throw var4;
      }
   }

   public void setPriority(EnumLoaderPriority priority) {
      if (priority.equals(EnumLoaderPriority.PARENT_FIRST) && this.parent == null) {
         throw new IllegalArgumentException("Can't set the priority to PARENT_FIRST if no parent class loader is set");
      } else {
         this.priority = priority;
      }
   }

   public void executeMain(String className, String methodName, String... args) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
      Thread.currentThread().setContextClassLoader(this);
      Class<?> mainClass = this.loadClass(className);
      Method method = mainClass.getMethod(methodName, String[].class);
      method.setAccessible(true);
      method.invoke(null, args);
   }
}
