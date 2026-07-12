package ast;

public interface ASTVisitor {
    void visit(ast.Program p);
    void visit(ast.Function f);
    void visit(ast.VarDecl v);
    void visit(ast.Assign a);
    void visit(ast.IfStmt i);
    void visit(ast.WhileStmt w);
    void visit(ast.ReturnStmt r);
    void visit(ast.Stmt.ExprStmt s);
    void visit(ast.LiteralExpr l);
    void visit(ast.VarExpr v);
    void visit(ast.BinaryExpr b);
    void visit(ast.CallExpr c);
    void visit(Stmt.BlockStmt block);
    void visit(ast.UnaryExpr u);
}
