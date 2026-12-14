import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

public class CalculatorFrame extends JFrame {
   private final CalculatorEngine engine = new CalculatorEngine();
   private final JLabel exprLabel = new JLabel(" ");
   private final JTextField display = new JTextField("0");
   private final HistoryPanel history = new HistoryPanel();
   private static final Color BG = new Color(0x1E1E2E);
   private static final Color DIGIT = new Color(0x313244);
   private static final Color OP = new Color(0x89B4FA);
   private static final Color EQUALS = new Color(0xF38BA8);
   private static final Color FUNC = new Color(0x45475A);

   public CalculatorFrame() {
      super("Interactive Calculator");
      this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      this.setSize(520, 640);
      this.setLocationRelativeTo((Component)null);
      this.getContentPane().setBackground(BG);
      this.setLayout(new BorderLayout(10, 10));
      JPanel displayPanel = new JPanel(new BorderLayout(4, 4));
      displayPanel.setBackground(BG);
      displayPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
      this.exprLabel.setForeground(new Color(0xA6ADC8));
      this.exprLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
      this.exprLabel.setHorizontalAlignment(SwingConstants.RIGHT);
      this.display.setEditable(false);
      this.display.setHorizontalAlignment(SwingConstants.RIGHT);
      this.display.setFont(new Font("Segoe UI", Font.BOLD, 36));
      this.display.setBackground(new Color(0x313244));
      this.display.setForeground(Color.WHITE);
      this.display.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
      displayPanel.add(this.exprLabel, "North");
      displayPanel.add(this.display, "Center");
      this.add(displayPanel, "North");
      JPanel keypad = new JPanel(new GridLayout(5, 4, 8, 8));
      keypad.setBackground(BG);
      keypad.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
      String[] labels = new String[]{"C", "⌫", "%", "/", "7", "8", "9", "*", "4", "5", "6", "-", "1", "2", "3", "+", "+/-", "0", ".", "="};

      for(String l : labels) {
         Color base;
         Color hover;
         Color press;
         if (l.equals("=")) {
            base = EQUALS;
            hover = EQUALS.brighter();
            press = EQUALS.darker();
         } else if (l.matches("[+\\-*/%]")) {
            base = OP;
            hover = OP.brighter();
            press = OP.darker();
         } else if (!l.equals("C") && !l.equals("⌫") && !l.equals("%") && !l.equals("+/-")) {
            base = DIGIT;
            hover = DIGIT.brighter();
            press = DIGIT.darker();
         } else {
            base = FUNC;
            hover = FUNC.brighter();
            press = FUNC.darker();
         }

         AnimatedButton b = new AnimatedButton(l, base, hover, press);
         b.addActionListener((e) -> this.handle(l));
         keypad.add(b);
      }

      this.add(keypad, "Center");
      this.add(this.history, "East");
      this.setupKeyBindings();
   }

   private void handle(String cmd) {
      switch (cmd) {
         case "%":
            this.engine.percent();
            break;
         case "*":
         case "+":
         case "-":
         case "/":
            this.engine.setOperator(cmd);
            break;
         case "=":
            String before = this.engine.getCurrent();
            String expr = this.engine.getExpression() + " " + before;
            this.engine.equals();
            if (!this.engine.isError()) {
               this.history.log(expr + " = " + this.engine.getCurrent());
            }
            break;
         case "C":
            this.engine.clear();
            break;
         case "⌫":
            this.engine.backspace();
            break;
         case "+/-":
            this.engine.toggleSign();
            break;
         default:
            if (cmd.equals(".")) {
               this.engine.inputDigit(".");
            } else {
               this.engine.inputDigit(cmd);
            }
            break;
      }

      this.refresh();
   }

   private void refresh() {
      this.display.setText(this.engine.getCurrent());
      this.exprLabel.setText(this.engine.getExpression().isEmpty() ? " " : this.engine.getExpression());
   }

   private void setupKeyBindings() {
      InputMap im = this.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
      ActionMap am = this.getRootPane().getActionMap();

      for(char c = '0'; c <= '9'; ++c) {
         final String d = String.valueOf(c);
         im.put(KeyStroke.getKeyStroke(c), "digit" + c);
         am.put("digit" + c, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
               CalculatorFrame.this.handle(d);
            }
         });
      }

      char[] ops = new char[]{'+', '-', '*', '/'};

      for(char c : ops) {
         final String o = String.valueOf(c);
         im.put(KeyStroke.getKeyStroke(c), "op" + c);
         am.put("op" + c, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
               CalculatorFrame.this.handle(o);
            }
         });
      }

      im.put(KeyStroke.getKeyStroke('.'), "dot");
      am.put("dot", new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            CalculatorFrame.this.handle(".");
         }
      });
      im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "eq");
      am.put("eq", new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            CalculatorFrame.this.handle("=");
         }
      });
      im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "bs");
      am.put("bs", new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            CalculatorFrame.this.handle("⌫");
         }
      });
      im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clr");
      am.put("clr", new AbstractAction() {
         public void actionPerformed(ActionEvent e) {
            CalculatorFrame.this.handle("C");
         }
      });
   }
}
