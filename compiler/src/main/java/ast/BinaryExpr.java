package ast;

public class BinaryExpr extends Expr {
    public final String op;
    public final Expr left;
    public final Expr right;

    public BinaryExpr(String op, Expr left, Expr right, int linea, int columna) {
        this.op = op;
        this.left = left;
        this.right = right;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
