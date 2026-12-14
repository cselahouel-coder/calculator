import java.math.BigDecimal;
import java.math.MathContext;

public class CalculatorEngine {
   private static final MathContext MC = new MathContext(12);
   private BigDecimal accumulator;
   private String pendingOp;
   private String current;
   private boolean freshInput;
   private boolean error;

   public CalculatorEngine() {
      this.accumulator = BigDecimal.ZERO;
      this.pendingOp = null;
      this.current = "0";
      this.freshInput = true;
      this.error = false;
   }

   public String getCurrent() {
      return this.current;
   }

   public String getExpression() {
      if (this.pendingOp == null) {
         return "";
      } else {
         return this.format(this.accumulator) + " " + this.pendingOp;
      }
   }

   public boolean isError() {
      return this.error;
   }

   public void inputDigit(String d) {
      if (this.error) {
         this.clear();
      }

      if (this.freshInput) {
         this.current = d.equals(".") ? "0." : d;
         this.freshInput = false;
      } else {
         if (d.equals(".") && this.current.contains(".")) {
            return;
         }

         if (this.current.equals("0") && !d.equals(".")) {
            this.current = d;
         } else {
            this.current = this.current + d;
         }
      }

   }

   public void toggleSign() {
      if (!this.error) {
         if (!this.current.equals("0")) {
            if (this.current.startsWith("-")) {
               this.current = this.current.substring(1);
            } else {
               this.current = "-" + this.current;
            }
         }

      }
   }

   public void percent() {
      if (!this.error) {
         try {
            BigDecimal v = new BigDecimal(this.current);
            this.current = this.format(v.divide(new BigDecimal(100), MC));
            this.freshInput = false;
         } catch (NumberFormatException var2) {
            this.showError();
         }

      }
   }

   public void backspace() {
      if (!this.error && !this.freshInput) {
         if (this.current.length() > 1 && (this.current.length() != 2 || !this.current.startsWith("-"))) {
            this.current = this.current.substring(0, this.current.length() - 1);
            if (this.current.equals("-") || this.current.isEmpty()) {
               this.current = "0";
               this.freshInput = true;
            }
         } else {
            this.current = "0";
            this.freshInput = true;
         }

      }
   }

   public void clear() {
      this.accumulator = BigDecimal.ZERO;
      this.pendingOp = null;
      this.current = "0";
      this.freshInput = true;
      this.error = false;
   }

   public void setOperator(String op) {
      if (!this.error) {
         if (this.pendingOp != null && !this.freshInput) {
            this.compute();
         }

         try {
            this.accumulator = new BigDecimal(this.current);
         } catch (NumberFormatException var3) {
            this.showError();
            return;
         }

         this.pendingOp = op;
         this.freshInput = true;
      }
   }

   public void equals() {
      if (!this.error) {
         if (this.pendingOp == null) {
            this.freshInput = true;
         } else {
            this.compute();
            this.pendingOp = null;
            this.freshInput = true;
         }
      }
   }

   private void compute() {
      try {
         BigDecimal result;
         BigDecimal b = new BigDecimal(this.current);
         switch (this.pendingOp) {
            case "*":
               result = this.accumulator.multiply(b, MC);
               break;
            case "+":
               result = this.accumulator.add(b, MC);
               break;
            case "-":
               result = this.accumulator.subtract(b, MC);
               break;
            case "/":
               if (b.compareTo(BigDecimal.ZERO) == 0) {
                  this.showError();
                  return;
               }
               result = this.accumulator.divide(b, MC);
               break;
            default:
               result = b;
               break;
         }

         this.current = this.format(result);
         this.accumulator = result;
      } catch (Exception var4) {
         this.showError();
      }

   }

   private void showError() {
      this.current = "Error";
      this.error = true;
      this.pendingOp = null;
      this.accumulator = BigDecimal.ZERO;
      this.freshInput = true;
   }

   private String format(BigDecimal v) {
      String s = v.stripTrailingZeros().toPlainString();
      if (s.equals("") || s.equals("-0")) {
         s = "0";
      }

      return s;
   }
}
