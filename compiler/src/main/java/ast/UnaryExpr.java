package ast;

public class UnaryExpr extends Expr {

    public final String op;
    public final Expr expr;

    public UnaryExpr(String op, Expr expr, int linea, int columna) {
        this.op = op;
        this.expr = expr;
        this.linea = linea;
        this.columna = columna;
    }

    @Override
    public void accept(ASTVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String acceptIR(IntermediateVisitor visitor) {
        return visitor.visit(this);
    }
}