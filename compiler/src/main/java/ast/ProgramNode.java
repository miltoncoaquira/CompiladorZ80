package ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProgramNode extends AbstractAstNode {
    private final List<FunctionNode> functions;

    public ProgramNode(List<FunctionNode> functions) {
        super(
                functions.isEmpty() ? 1 : functions.get(0).getLine(),
                functions.isEmpty() ? 1 : functions.get(0).getColumn()
        );
        this.functions = Collections.unmodifiableList(
                new ArrayList<>(functions)
        );
    }

    public List<FunctionNode> getFunctions() {
        return functions;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitProgram(this);
    }

    @Override
    public String toString() {
        return AstPrinter.print(this);
    }
}
