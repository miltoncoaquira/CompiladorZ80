package ast;

public class BinaryExpressionNode extends ExpressionNode {
    private final ExpressionNode left;
    private final BinaryOperator operator;
    private final ExpressionNode right;

    public BinaryExpressionNode(
            ExpressionNode left,
            BinaryOperator operator,
            ExpressionNode right,
            int line,
            int column) {
        super(line, column);
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public ExpressionNode getLeft() {
        return left;
    }

    public BinaryOperator getOperator() {
        return operator;
    }

    public ExpressionNode getRight() {
        return right;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitBinaryExpression(this);
    }
}
