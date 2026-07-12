package ast;

public class IfStmt extends Stmt {
    public final Expr cond;
    public final Stmt thenBranch;
    public final Stmt elseBranch; // may be null

    public IfStmt(Expr cond, Stmt thenBranch, Stmt elseBranch, int linea, int columna) {
        this.cond = cond;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
