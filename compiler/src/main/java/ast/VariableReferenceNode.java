package ast;

public class VariableReferenceNode extends ExpressionNode {
    private final String name;

    public VariableReferenceNode(
            String name,
            int line,
            int column) {
        super(line, column);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitVariableReference(this);
    }
}
