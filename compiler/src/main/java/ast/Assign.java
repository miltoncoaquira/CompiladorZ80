package ast;

public class Assign extends Stmt {
    public final String target;
    public final Expr value;

    public Assign(String target, Expr value, int linea, int columna) {
        this.target = target;
        this.value = value;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
