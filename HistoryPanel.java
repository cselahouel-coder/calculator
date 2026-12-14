import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class HistoryPanel extends JPanel {
   private final JTextArea area = new JTextArea();
   private final JButton clearBtn;

   public HistoryPanel() {
      super(new BorderLayout(8, 8));
      this.setBackground(new Color(0x1E1E2E));
      this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      this.setPreferredSize(new Dimension(220, 0));
      JLabel header = new JLabel("History");
      header.setForeground(Color.WHITE);
      header.setFont(new Font("Segoe UI", Font.BOLD, 16));
      this.add(header, "North");
      this.area.setEditable(false);
      this.area.setBackground(new Color(0x313244));
      this.area.setForeground(Color.WHITE);
      this.area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      JScrollPane scroll = new JScrollPane(this.area);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      this.add(scroll, "Center");
      this.clearBtn = new AnimatedButton("Clear History", new Color(0x45475A), new Color(0x585B70), new Color(0x313244));
      this.clearBtn.addActionListener((e) -> this.area.setText(""));
      this.add(this.clearBtn, "South");
   }

   public void log(String entry) {
      this.area.append(entry + "\n");
      this.area.setCaretPosition(this.area.getDocument().getLength());
   }
}
