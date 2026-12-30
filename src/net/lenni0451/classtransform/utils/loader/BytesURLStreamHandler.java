package net.lenni0451.classtransform.utils.loader;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

class BytesURLStreamHandler extends URLStreamHandler {
   private final byte[] bytes;

   static URL createURL(String name, byte[] bytes) {
      try {
         return new URL("x-buffer", null, -1, name, new BytesURLStreamHandler(bytes));
      } catch (MalformedURLException var3) {
         throw new RuntimeException("This should never have happened", var3);
      }
   }

   private BytesURLStreamHandler(byte[] bytes) {
      this.bytes = bytes;
   }

   @Override
   protected URLConnection openConnection(URL url) {
      return new BytesURLConnection(url, this.bytes);
   }
}
