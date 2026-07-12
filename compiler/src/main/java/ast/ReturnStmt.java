package ast;

public class ReturnStmt extends Stmt {
    public final Expr value; // may be null

    public ReturnStmt(Expr value, int linea, int columna) {
        this.value = value;
        this.linea = linea;
        this.columna = columna;

        System.out.println(
            "Constructor ReturnStmt -> linea=" + linea +
            " columna=" + columna
        );
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
