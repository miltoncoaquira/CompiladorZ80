package ast;

import java.util.List;

public class CallExpr extends Expr {
    public final String name;
    public final List<Expr> args;

    public CallExpr(String name, List<Expr> args, int linea, int columna) {
        this.name = name;
        this.args = args;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
