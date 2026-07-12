package ast;

public interface IntermediateVisitor {
    String visit(Program p);
    String visit(Function f);
    String visit(VarDecl v);
    String visit(Assign a);
    String visit(BinaryExpr b);
    String visit(LiteralExpr l);
    String visit(VarExpr v);
    String visit(CallExpr c);
    String visit(IfStmt i);
    String visit(WhileStmt w);
    String visit(ReturnStmt r);
    String visit(Stmt.ExprStmt s);
    String visit(Stmt.BlockStmt block);
    String visit(UnaryExpr u);
}
