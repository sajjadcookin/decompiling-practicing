package net.lenni0451.classtransform.utils.loader;

import java.net.URL;
import java.util.Enumeration;
import java.util.NoSuchElementException;

class URLEnumeration implements Enumeration<URL> {
   private final URL[] values;
   private int index = 0;

   URLEnumeration(URL... values) {
      this.values = values;
   }

   @Override
   public boolean hasMoreElements() {
      return this.index < this.values.length;
   }

   public URL nextElement() {
      if (!this.hasMoreElements()) {
         throw new NoSuchElementException();
      } else {
         return this.values[this.index++];
      }
   }
}
