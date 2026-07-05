package ast;

import semantic.TipoDato;

public class VariableDeclarationNode extends StatementNode {
    private final TipoDato type;
    private final String name;
    private final boolean constant;
    private final ExpressionNode initializer;

    public VariableDeclarationNode(
            TipoDato type,
            String name,
            boolean constant,
            ExpressionNode initializer,
            int line,
            int column) {
        super(line, column);
        this.type = type;
        this.name = name;
        this.constant = constant;
        this.initializer = initializer;
    }

    public TipoDato getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public boolean isConstant() {
        return constant;
    }

    public ExpressionNode getInitializer() {
        return initializer;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitVariableDeclaration(this);
    }
}
