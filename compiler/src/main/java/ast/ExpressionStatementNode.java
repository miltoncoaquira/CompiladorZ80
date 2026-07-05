package ast;

public class ExpressionStatementNode extends StatementNode {
    private final ExpressionNode expression;

    public ExpressionStatementNode(
            ExpressionNode expression,
            int line,
            int column) {
        super(line, column);
        this.expression = expression;
    }

    public ExpressionNode getExpression() {
        return expression;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitExpressionStatement(this);
    }
}
