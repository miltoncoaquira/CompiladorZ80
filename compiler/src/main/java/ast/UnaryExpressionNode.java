package ast;

public class UnaryExpressionNode extends ExpressionNode {
    private final UnaryOperator operator;
    private final ExpressionNode operand;

    public UnaryExpressionNode(
            UnaryOperator operator,
            ExpressionNode operand,
            int line,
            int column) {
        super(line, column);
        this.operator = operator;
        this.operand = operand;
    }

    public UnaryOperator getOperator() {
        return operator;
    }

    public ExpressionNode getOperand() {
        return operand;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitUnaryExpression(this);
    }
}
