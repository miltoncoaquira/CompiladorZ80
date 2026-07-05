package ast;

public interface AstVisitor<R> {
    R visitProgram(ProgramNode node);
    R visitFunction(FunctionNode node);
    R visitParameter(ParameterNode node);
    R visitBlock(BlockNode node);
    R visitVariableDeclaration(VariableDeclarationNode node);
    R visitAssignment(AssignmentNode node);
    R visitExpressionStatement(ExpressionStatementNode node);
    R visitIf(IfNode node);
    R visitWhile(WhileNode node);
    R visitReturn(ReturnNode node);
    R visitBinaryExpression(BinaryExpressionNode node);
    R visitUnaryExpression(UnaryExpressionNode node);
    R visitLiteralExpression(LiteralExpressionNode node);
    R visitVariableReference(VariableReferenceNode node);
    R visitCallExpression(CallExpressionNode node);
}
