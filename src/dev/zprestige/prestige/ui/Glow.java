package dev.zprestige.prestige.ui;

public final class Glow {
   public static int SEGMENTS = Integer.getInteger("glowSeg", 0);

   private Glow() {
   }

   public static void draw(float time) {
      if (!Boolean.getBoolean("noGlow")) {
         float[] c1 = Theme.slot(33);
         float[] c2 = Theme.slot(34);
         float[] c3 = Theme.slot(35);
         if (c1[3] > 0.001F || c2[3] > 0.001F || c3[3] > 0.001F) {
            Lib.pushClip(0.0F, 0.0F, 1100.0F, 700.0F);
            float v36 = (float)Math.sin(time * 0.09F + 2.4F) * 18.0F;
            float v37 = (float)Math.sin(time * 0.15F) * 10.0F;
            float v38 = (float)Math.sin(time * 0.1F + 0.7F) * 14.0F;
            float v39 = (float)Math.sin(time * 0.12F + 1.9F) * 9.0F;
            float v40 = ((float)Math.sin(time * 0.18F * (float) (Math.PI * 2)) * 0.5F + 0.5F) * 0.1F + 0.9F;
            float v41 = (float)Math.sin(time * 0.13F + 1.2F) * 8.0F + 280.0F;
            float v42 = (float)Math.sin(time * 0.11F);
            orb(v42 * 12.0F + 550.0F, v41, 520.0F, c1, v40);
            float v43 = (float)Math.sin(time * 0.22F * (float) (Math.PI * 2) + 1.3F);
            orb(v36 + 120.0F, v37 + 504.00003F, 460.0F, c2, ((v43 * 0.5F + 0.5F) * 0.1F + 0.9F) * 1.5F);
            float v44 = (float)Math.sin(time * 0.2F * (float) (Math.PI * 2) + 2.7F);
            orb(v38 + 1140.0F, v39 - 50.0F, 310.0F, c3, (v44 * 0.5F + 0.5F) * 0.1F + 0.9F);
            Lib.popClip();
         }
      }
   }

   static void orb(float cx, float cy, float radius, float[] col, float scale) {
      float v7 = Math.min(0.95F, scale * col[3]);
      if (!(v7 < 0.001F)) {
         float v10 = 1.0F - (float)Math.pow(1.0F - v7, 0.017857144F);

         for (int k = 55; k >= 0; k--) {
            float v13 = k / 55.0F;
            float v15 = v13 * v10;
            float r = (1.0F - v13) * radius;
            if (v15 >= 2.5E-4F) {
               circleFilledSeg(cx, cy, r, new float[]{col[0], col[1], col[2], v15}, SEGMENTS);
            }
         }
      }
   }

   static void circleFilledSeg(float cx, float cy, float r, float[] c, int seg) {
      int cc = Lib.col(c);
      if ((cc & 0xFF000000) != 0 && r >= 0.5F) {
         Lib.dl.addCircleFilled(Lib.ox + cx * Lib.scale, Lib.oy + cy * Lib.scale, r * Lib.scale, cc, seg);
      }
   }
}
