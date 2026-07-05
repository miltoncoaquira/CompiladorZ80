package ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CallExpressionNode extends ExpressionNode {
    private final String name;
    private final List<ExpressionNode> arguments;

    public CallExpressionNode(
            String name,
            List<ExpressionNode> arguments,
            int line,
            int column) {
        super(line, column);
        this.name = name;
        this.arguments = Collections.unmodifiableList(
                new ArrayList<>(arguments)
        );
    }

    public String getName() {
        return name;
    }

    public List<ExpressionNode> getArguments() {
        return arguments;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitCallExpression(this);
    }
}
