package ast;

public abstract class Stmt extends ASTNode {
    public static class ExprStmt extends Stmt {
        public final Expr expr;
        public ExprStmt(Expr expr, int linea, int columna) {
            this.expr = expr;
            this.linea = linea;
            this.columna = columna;
        }
        public void accept(ASTVisitor visitor) { visitor.visit(this); }
        public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
    }

    public static class BlockStmt extends Stmt {
        public final java.util.List<Stmt> statements;
        public BlockStmt(java.util.List<Stmt> statements, int linea, int columna) {
            this.statements = statements;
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
}
