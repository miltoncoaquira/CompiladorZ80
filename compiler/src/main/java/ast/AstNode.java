package ast;

public interface AstNode {
    int getLine();
    int getColumn();
    <R> R accept(AstVisitor<R> visitor);
}
