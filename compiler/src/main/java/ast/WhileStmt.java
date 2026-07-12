package ast;

public class WhileStmt extends Stmt {
    public final Expr cond;
    public final Stmt body;

    public WhileStmt(Expr cond, Stmt body, int linea, int columna) {
        this.cond = cond;
        this.body = body;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
