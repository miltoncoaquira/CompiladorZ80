package ast;

public abstract class AbstractAstNode implements AstNode {
    private final int line;
    private final int column;

    protected AbstractAstNode(int line, int column) {
        this.line = line;
        this.column = column;
    }

    @Override
    public int getLine() {
        return line;
    }

    @Override
    public int getColumn() {
        return column;
    }
}
