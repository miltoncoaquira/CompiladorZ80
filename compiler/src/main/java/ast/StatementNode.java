package ast;

public abstract class StatementNode extends AbstractAstNode {
    protected StatementNode(int line, int column) {
        super(line, column);
    }
}
