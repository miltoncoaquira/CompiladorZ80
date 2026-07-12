package ir;

public class IRInstruction {
    public final String op;
    public final String result;
    public final String arg1;
    public final String arg2;

    public IRInstruction(String op, String result, String arg1, String arg2) {
        this.op = op;
        this.result = result;
        this.arg1 = arg1;
        this.arg2 = arg2;
    }

    public static IRInstruction label(String name) {
        return new IRInstruction("label", name, null, null);
    }

    @Override
    public String toString() {
        switch (op) {
            case "label":
                return result + ":";
            case "alloc":
                return "alloc " + result;
            case "const":
                return result + " = " + arg1;
            case "assign":
                return result + " = " + arg1;
            case "param":
                return "param " + result;
            case "call":
                return result + " = call " + arg1 + ", " + arg2;
            case "goto":
                return "goto " + result;
            case "if_goto":
                return "if " + arg1 + " goto " + result;
            case "return":
                if (result == null)
                    return "return";
                return "return " + result;
            case "!":
                return result + " = !" + arg1;
            case "u-":
                return result + " = -" + arg1;
            case "+":
            case "-":
            case "*":
            case "/":
            case "%":
            case "<":
            case "<=":
            case ">":
            case ">=":
            case "==":
            case "!=":
            case "&&":
            case "||":
                return result + " = " + arg1 + " " + op + " " + arg2;
            default:
                // Formato genérico para futuras instrucciones
                StringBuilder sb = new StringBuilder(op);
                if (result != null)
                    sb.append(" ").append(result);
                if (arg1 != null)
                    sb.append(" ").append(arg1);
                if (arg2 != null)
                    sb.append(" ").append(arg2);
                return sb.toString();
        }
    }
}
