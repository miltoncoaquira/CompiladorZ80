package ast;

public class VarExpr extends Expr {
    public final String name;

    public VarExpr(String name, int linea, int columna) {
        this.name = name;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
