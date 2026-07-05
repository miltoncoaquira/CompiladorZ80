package ast;

public abstract class ExpressionNode extends AbstractAstNode {
    protected ExpressionNode(int line, int column) {
        super(line, column);
    }
}
