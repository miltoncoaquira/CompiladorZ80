package ast;

public class ReturnNode extends StatementNode {
    private final ExpressionNode expression;

    public ReturnNode(
            ExpressionNode expression,
            int line,
            int column) {
        super(line, column);
        this.expression = expression;
    }

    public ExpressionNode getExpression() {
        return expression;
    }

    public boolean hasExpression() {
        return expression != null;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitReturn(this);
    }
}
