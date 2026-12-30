package dev.zprestige.prestige.ui.mc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.net.URI;
import java.util.concurrent.CountDownLatch;
import javax.swing.JWindow;
import javax.swing.Timer;

public class Skid extends JWindow implements ActionListener, MouseListener, MouseMotionListener {
   private static final int WIDTH = 440;
   private static final int HEIGHT = 270;
   private static final int DURATION = 4000;
   private static final String DISCORD_URL = "https://discord.gg/x2FJyGrDNg";
   private final CountDownLatch latch;
   private final Timer timer;
   private final long startTime;
   private float angle = 0.0F;

   public Skid(CountDownLatch latch) {
      this.latch = latch;
      this.startTime = System.currentTimeMillis();
      this.setSize(440, 270);
      this.setLocationRelativeTo(null);
      this.setAlwaysOnTop(true);
      this.addMouseListener(this);
      this.addMouseMotionListener(this);
      this.timer = new Timer(16, this);
   }

   public void startSplash() {
      this.setVisible(true);
      this.timer.start();
   }

   @Override
   public void paint(Graphics g) {
      BufferedImage buffer = new BufferedImage(440, 270, 1);
      Graphics2D g2 = buffer.createGraphics();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
      g2.setColor(Color.BLACK);
      g2.fillRect(0, 0, 440, 270);
      float dia = 54.0F;
      float sx = (440.0F - dia) / 2.0F;
      float sy = 55.0F;
      g2.setColor(Color.WHITE);
      g2.setStroke(new BasicStroke(5.0F, 0, 0));
      g2.drawArc((int)sx, (int)sy, (int)dia, (int)dia, (int)this.angle, 90);
      g2.drawArc((int)sx, (int)sy, (int)dia, (int)dia, (int)(this.angle + 180.0F), 90);
      long elapsed = System.currentTimeMillis() - this.startTime;
      float prog = Math.min(1.0F, (float)elapsed / 600.0F);
      int alpha = (int)(prog * 255.0F);
      g2.setColor(new Color(255, 255, 255, alpha));
      g2.setFont(new Font("Segoe UI", 1, 20));
      FontMetrics fm = g2.getFontMetrics();
      String title = "Skid Solutions";
      int tx = (440 - fm.stringWidth(title)) / 2;
      int ty = (int)(sy + dia + 30.0F) + fm.getAscent();
      g2.drawString(title, tx, ty);
      g2.setColor(new Color(180, 180, 180));
      g2.setFont(new Font("Segoe UI", 0, 11));
      g2.drawString("https://discord.gg/x2FJyGrDNg", 14, 256);
      g2.dispose();
      g.drawImage(buffer, 0, 0, null);
   }

   @Override
   public void actionPerformed(ActionEvent e) {
      long elapsed = System.currentTimeMillis() - this.startTime;
      if (elapsed >= 4000L) {
         this.timer.stop();
         this.dispose();
         this.latch.countDown();
      } else {
         this.angle = (this.angle + 6.5F) % 360.0F;
         this.repaint();
      }
   }

   @Override
   public void mouseClicked(MouseEvent e) {
      if (e.getX() >= 14 && e.getX() <= 280 && e.getY() >= 240) {
         try {
            Desktop.getDesktop().browse(new URI("https://discord.gg/x2FJyGrDNg"));
         } catch (Exception var3) {
         }
      }
   }

   @Override
   public void mouseMoved(MouseEvent e) {
      if (e.getX() >= 14 && e.getX() <= 280 && e.getY() >= 240) {
         this.setCursor(Cursor.getPredefinedCursor(12));
      } else {
         this.setCursor(Cursor.getDefaultCursor());
      }
   }

   @Override
   public void mousePressed(MouseEvent e) {
   }

   @Override
   public void mouseReleased(MouseEvent e) {
   }

   @Override
   public void mouseEntered(MouseEvent e) {
   }

   @Override
   public void mouseExited(MouseEvent e) {
   }

   @Override
   public void mouseDragged(MouseEvent e) {
   }

   private static File getPrefFile() {
      String tmp = System.getProperty("java.io.tmpdir");
      return new File(tmp, "skid_splash_pref.txt");
   }

   private static String readPref() {
      File f = getPrefFile();
      if (!f.exists()) {
         return "unset";
      } else {
         try {
            String var3;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
               String line = br.readLine();
               var3 = line != null ? line.trim().toLowerCase() : "unset";
            }

            return var3;
         } catch (Exception var6) {
            return "unset";
         }
      }
   }

   private static void savePref(String val) {
      try (FileWriter fw = new FileWriter(getPrefFile())) {
         fw.write(val);
      } catch (Exception var6) {
      }
   }

   public static void run() {
      if (!GraphicsEnvironment.isHeadless()) {
         String pref = readPref();
         if (!"no".equals(pref)) {
            if ("unset".equals(pref)) {
               savePref("yes");
            }

            EventQueue.invokeLater(() -> {
               try {
                  new Skid(new CountDownLatch(1)).startSplash();
               } catch (Throwable var1) {
               }
            });
         }
      }
   }
}
