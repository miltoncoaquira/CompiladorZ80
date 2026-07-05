package ast;

public class AssignmentNode extends StatementNode {
    private final String name;
    private final AssignmentOperator operator;
    private final ExpressionNode expression;

    public AssignmentNode(
            String name,
            AssignmentOperator operator,
            ExpressionNode expression,
            int line,
            int column) {
        super(line, column);
        this.name = name;
        this.operator = operator;
        this.expression = expression;
    }

    public String getName() {
        return name;
    }

    public AssignmentOperator getOperator() {
        return operator;
    }

    public ExpressionNode getExpression() {
        return expression;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitAssignment(this);
    }
}
