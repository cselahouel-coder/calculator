import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.Timer;

public class AnimatedButton extends JButton {
   private Color baseColor;
   private Color hoverColor;
   private Color pressColor;
   private float hoverProgress = 0.0F;
   private float pressProgress = 0.0F;
   private Timer hoverTimer;
   private Timer pressTimer;
   private boolean hovering = false;

   public AnimatedButton(String text, Color base, Color hover, Color press) {
      super(text);
      this.baseColor = base;
      this.hoverColor = hover;
      this.pressColor = press;
      this.setFocusPainted(false);
      this.setBorderPainted(false);
      this.setContentAreaFilled(false);
      this.setOpaque(false);
      this.setFont(new Font("Segoe UI", Font.BOLD, 18));
      this.setForeground(Color.WHITE);
      this.addMouseListener(new MouseAdapter() {
         public void mouseEntered(MouseEvent e) {
            AnimatedButton.this.hovering = true;
            AnimatedButton.this.startHover();
         }

         public void mouseExited(MouseEvent e) {
            AnimatedButton.this.hovering = false;
            AnimatedButton.this.startHover();
         }

         public void mousePressed(MouseEvent e) {
            AnimatedButton.this.startPress(true);
         }

         public void mouseReleased(MouseEvent e) {
            AnimatedButton.this.startPress(false);
         }
      });
   }

   private void startHover() {
      if (this.hoverTimer != null) {
         this.hoverTimer.stop();
      }

      this.hoverTimer = new Timer(16, (e) -> {
         float target = this.hovering ? 1.0F : 0.0F;
         this.hoverProgress += (target - this.hoverProgress) * 0.2F;
         if (Math.abs(this.hoverProgress - target) < 0.01F) {
            this.hoverProgress = target;
            this.hoverTimer.stop();
         }

         this.repaint();
      });
      this.hoverTimer.start();
   }

   private void startPress(boolean down) {
      if (this.pressTimer != null) {
         this.pressTimer.stop();
      }

      this.pressTimer = new Timer(16, (e) -> {
         float target = down ? 1.0F : 0.0F;
         this.pressProgress += (target - this.pressProgress) * 0.25F;
         if (Math.abs(this.pressProgress - target) < 0.01F) {
            this.pressProgress = target;
            this.pressTimer.stop();
         }

         this.repaint();
      });
      this.pressTimer.start();
   }

   protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D)g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = this.getWidth();
      int h = this.getHeight();
      Color c = this.blend(this.baseColor, this.hoverColor, this.hoverProgress);
      if (this.pressProgress > 0.0F) {
         c = this.blend(c, this.pressColor, this.pressProgress);
      }

      g2.setColor(c);
      g2.fill(new RoundRectangle2D.Float(4.0F, 4.0F, (float)(w - 8), (float)(h - 8), 16.0F, 16.0F));
      if (this.pressProgress > 0.0F) {
         int r = (int)((float)Math.max(w, h) * this.pressProgress);
         g2.setColor(new Color(255, 255, 255, (int)(60.0F * (1.0F - this.pressProgress))));
         g2.fillOval(w / 2 - r / 2, h / 2 - r / 2, r, r);
      }

      g2.dispose();
      super.paintComponent(g);
   }

   private Color blend(Color a, Color b, float t) {
      int r = (int)((float)a.getRed() + (float)(b.getRed() - a.getRed()) * t);
      int g = (int)((float)a.getGreen() + (float)(b.getGreen() - a.getGreen()) * t);
      int bl = (int)((float)a.getBlue() + (float)(b.getBlue() - a.getBlue()) * t);
      return new Color(r, g, bl);
   }
}
