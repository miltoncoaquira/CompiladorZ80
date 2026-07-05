package ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BlockNode extends StatementNode {
    private final List<StatementNode> statements;

    public BlockNode(
            List<StatementNode> statements,
            int line,
            int column) {
        super(line, column);
        this.statements = Collections.unmodifiableList(
                new ArrayList<>(statements)
        );
    }

    public List<StatementNode> getStatements() {
        return statements;
    }

    @Override
    public <R> R accept(AstVisitor<R> visitor) {
        return visitor.visitBlock(this);
    }
}
