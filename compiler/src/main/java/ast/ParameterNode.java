package ast;

import semantic.TipoDato;

public class ParameterNode extends AbstractAstNode {
    private final String name;
    private final TipoDato type;

    public ParameterNode(
            String name,
            TipoDato type,
            int line,
            int column) {
        super(line, column);
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public TipoDato getType() {
        return type;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitParameter(this);
    }
}
