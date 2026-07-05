package ast;

import semantic.TipoDato;

public class LiteralExpressionNode extends ExpressionNode {
    private final TipoDato type;
    private final Object value;

    public LiteralExpressionNode(
            TipoDato type,
            Object value,
            int line,
            int column) {
        super(line, column);
        this.type = type;
        this.value = value;
    }

    public TipoDato getType() {
        return type;
    }

    public Object getValue() {
        return value;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitLiteralExpression(this);
    }
}
