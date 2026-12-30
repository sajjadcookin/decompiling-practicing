package dev.zprestige.prestige.ui.mc;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;

final class Icons {
   static final String[] FILES = new String[]{
      "logo.png",
      "categories/combat.png",
      "categories/mace.png",
      "categories/misc.png",
      "categories/movement.png",
      "categories/spear.png",
      "categories/visual.png",
      "other/menu.png",
      "other/themes.png",
      "other/configs.png",
      "other/social.png",
      "other/keyboard.png"
   };

   private Icons() {
   }

   static long[] load() throws Exception {
      long[] ids = new long[FILES.length];
      int prevUnit = GL11.glGetInteger(34016);
      GL13.glActiveTexture(33984);
      int prev = GL11.glGetInteger(32873);
      int prevPbo = GL11.glGetInteger(35055);
      int prevRow = GL11.glGetInteger(3314);
      int prevSkipP = GL11.glGetInteger(3316);
      int prevSkipR = GL11.glGetInteger(3315);
      int prevAlign = GL11.glGetInteger(3317);
      GL15.glBindBuffer(35052, 0);
      GL11.glPixelStorei(3314, 0);
      GL11.glPixelStorei(3316, 0);
      GL11.glPixelStorei(3315, 0);

      for (int i = 0; i < FILES.length; i++) {
         BufferedImage img;
         try (InputStream in = Icons.class.getResourceAsStream("/prestige_ui/icons/" + FILES[i])) {
            img = ImageIO.read(in);
         }

         int w = img.getWidth();
         int h = img.getHeight();
         int[] px = img.getRGB(0, 0, w, h, null, 0, w);
         ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);

         for (int p : px) {
            buf.put((byte)(p >> 16 & 0xFF)).put((byte)(p >> 8 & 0xFF)).put((byte)(p & 0xFF)).put((byte)(p >>> 24 & 0xFF));
         }

         buf.flip();
         int tex = GL11.glGenTextures();
         GL11.glBindTexture(3553, tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glPixelStorei(3317, 1);
         GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, buf);
         ids[i] = tex;
      }

      GL11.glBindTexture(3553, prev);
      GL15.glBindBuffer(35052, prevPbo);
      GL11.glPixelStorei(3314, prevRow);
      GL11.glPixelStorei(3316, prevSkipP);
      GL11.glPixelStorei(3315, prevSkipR);
      GL11.glPixelStorei(3317, prevAlign);
      GL13.glActiveTexture(prevUnit);
      return ids;
   }
}
