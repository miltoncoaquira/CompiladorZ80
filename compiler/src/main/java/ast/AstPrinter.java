package ast;

import java.util.Iterator;

public class AstPrinter implements AstVisitor<Void> {
    private final StringBuilder builder = new StringBuilder();
    private int depth;

    public static String print(ProgramNode program) {
        AstPrinter printer = new AstPrinter();
        program.accept(printer);
        return printer.builder.toString();
    }

    @Override
    public Void visitProgram(ProgramNode node) {
        line("Program");
        depth++;
        for (FunctionNode function : node.getFunctions()) {
            function.accept(this);
        }
        depth--;
        return null;
    }

    @Override
    public Void visitFunction(FunctionNode node) {
        line("Function " + node.getReturnType() + " " + node.getName());
        depth++;
        line("Parameters");
        depth++;
        if (node.getParameters().isEmpty()) {
            line("(none)");
        } else {
            for (ParameterNode parameter : node.getParameters()) {
                parameter.accept(this);
            }
        }
        depth--;
        node.getBody().accept(this);
        depth--;
        return null;
    }

    @Override
    public Void visitParameter(ParameterNode node) {
        line(node.getType() + " " + node.getName());
        return null;
    }

    @Override
    public Void visitBlock(BlockNode node) {
        line("Block");
        depth++;
        if (node.getStatements().isEmpty()) {
            line("(empty)");
        } else {
            for (StatementNode statement : node.getStatements()) {
                statement.accept(this);
            }
        }
        depth--;
        return null;
    }

    @Override
    public Void visitVariableDeclaration(VariableDeclarationNode node) {
        line(
                (node.isConstant() ? "ConstDecl " : "VarDecl ")
                        + node.getType()
                        + " "
                        + node.getName()
        );
        if (node.getInitializer() != null) {
            depth++;
            line("Initializer");
            depth++;
            node.getInitializer().accept(this);
            depth -= 2;
        }
        return null;
    }

    @Override
    public Void visitAssignment(AssignmentNode node) {
        line("Assign " + node.getName() + " " + node.getOperator().getLexeme());
        depth++;
        node.getExpression().accept(this);
        depth--;
        return null;
    }

    @Override
    public Void visitExpressionStatement(ExpressionStatementNode node) {
        line("ExpressionStatement");
        depth++;
        node.getExpression().accept(this);
        depth--;
        return null;
    }

    @Override
    public Void visitIf(IfNode node) {
        line("If");
        depth++;
        line("Condition");
        depth++;
        node.getCondition().accept(this);
        depth--;
        line("Then");
        depth++;
        node.getThenBranch().accept(this);
        depth--;
        if (node.hasElseBranch()) {
            line("Else");
            depth++;
            node.getElseBranch().accept(this);
            depth--;
        }
        depth--;
        return null;
    }

    @Override
    public Void visitWhile(WhileNode node) {
        line("While");
        depth++;
        line("Condition");
        depth++;
        node.getCondition().accept(this);
        depth--;
        line("Body");
        depth++;
        node.getBody().accept(this);
        depth -= 2;
        return null;
    }

    @Override
    public Void visitReturn(ReturnNode node) {
        line("Return");
        if (node.hasExpression()) {
            depth++;
            node.getExpression().accept(this);
            depth--;
        }
        return null;
    }

    @Override
    public Void visitBinaryExpression(BinaryExpressionNode node) {
        line("Binary " + node.getOperator().getLexeme());
        depth++;
        node.getLeft().accept(this);
        node.getRight().accept(this);
        depth--;
        return null;
    }

    @Override
    public Void visitUnaryExpression(UnaryExpressionNode node) {
        line("Unary " + node.getOperator().getLexeme());
        depth++;
        node.getOperand().accept(this);
        depth--;
        return null;
    }

    @Override
    public Void visitLiteralExpression(LiteralExpressionNode node) {
        line("Literal " + node.getType() + " " + node.getValue());
        return null;
    }

    @Override
    public Void visitVariableReference(VariableReferenceNode node) {
        line("VarRef " + node.getName());
        return null;
    }

    @Override
    public Void visitCallExpression(CallExpressionNode node) {
        line("Call " + node.getName());
        depth++;
        if (node.getArguments().isEmpty()) {
            line("(no arguments)");
        } else {
            Iterator<ExpressionNode> iterator = node.getArguments().iterator();
            while (iterator.hasNext()) {
                iterator.next().accept(this);
            }
        }
        depth--;
        return null;
    }

    private void line(String text) {
        builder.append("  ".repeat(Math.max(0, depth)))
                .append(text)
                .append('\n');
    }
}
