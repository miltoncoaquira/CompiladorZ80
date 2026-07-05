package ast;

import semantic.TipoDato;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FunctionNode extends AbstractAstNode {
    private final String name;
    private final TipoDato returnType;
    private final List<ParameterNode> parameters;
    private final BlockNode body;

    public FunctionNode(
            String name,
            TipoDato returnType,
            List<ParameterNode> parameters,
            BlockNode body,
            int line,
            int column) {
        super(line, column);
        this.name = name;
        this.returnType = returnType;
        this.parameters = Collections.unmodifiableList(
                new ArrayList<>(parameters)
        );
        this.body = body;
    }

    public String getName() {
        return name;
    }

    public TipoDato getReturnType() {
        return returnType;
    }

    public List<ParameterNode> getParameters() {
        return parameters;
    }

    public BlockNode getBody() {
        return body;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitFunction(this);
    }
}
