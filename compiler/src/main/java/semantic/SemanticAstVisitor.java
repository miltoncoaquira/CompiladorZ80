package semantic;

import ast.AssignmentNode;
import ast.AssignmentOperator;
import ast.AstVisitor;
import ast.BinaryExpressionNode;
import ast.BinaryOperator;
import ast.BlockNode;
import ast.CallExpressionNode;
import ast.ExpressionNode;
import ast.ExpressionStatementNode;
import ast.FunctionNode;
import ast.IfNode;
import ast.LiteralExpressionNode;
import ast.ParameterNode;
import ast.ProgramNode;
import ast.ReturnNode;
import ast.StatementNode;
import ast.UnaryExpressionNode;
import ast.UnaryOperator;
import ast.VariableDeclarationNode;
import ast.VariableReferenceNode;
import ast.WhileNode;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class SemanticAstVisitor implements AstVisitor<Void> {
    private final AnalizadorSemantico semantico;
    private final Map<ExpressionNode, TipoDato> expressionTypes;

    public SemanticAstVisitor(AnalizadorSemantico semantico) {
        this.semantico = semantico;
        this.expressionTypes = new IdentityHashMap<>();
    }

    public AnalizadorSemantico analyze(ProgramNode program) {
        program.accept(this);
        return semantico;
    }

    @Override
    public Void visitProgram(ProgramNode node) {
        for (FunctionNode function : node.getFunctions()) {
            List<TipoDato> parameterTypes = new ArrayList<>();
            for (ParameterNode parameter : function.getParameters()) {
                parameterTypes.add(parameter.getType());
            }

            semantico.declararFuncion(
                    function.getName(),
                    function.getReturnType(),
                    parameterTypes,
                    function.getLine(),
                    function.getColumn()
            );
        }

        for (FunctionNode function : node.getFunctions()) {
            function.accept(this);
        }

        return null;
    }

    @Override
    public Void visitFunction(FunctionNode node) {
        semantico.entrarFuncion(
                node.getName(),
                node.getReturnType(),
                node.getLine(),
                node.getColumn()
        );

        for (ParameterNode parameter : node.getParameters()) {
            semantico.declararParametro(
                    parameter.getName(),
                    parameter.getType(),
                    parameter.getLine(),
                    parameter.getColumn(),
                    false
            );
        }

        node.getBody().accept(this);
        semantico.salirFuncion();
        return null;
    }

    @Override
    public Void visitParameter(ParameterNode node) {
        return null;
    }

    @Override
    public Void visitBlock(BlockNode node) {
        semantico.entrarBloque();

        for (StatementNode statement : node.getStatements()) {
            statement.accept(this);
        }

        semantico.salirScope();
        return null;
    }

    @Override
    public Void visitVariableDeclaration(VariableDeclarationNode node) {
        semantico.verificarCodigoInalcanzable(
                node.getLine(),
                node.getColumn()
        );

        boolean declarada = semantico.declararVariable(
                node.getName(),
                node.getType(),
                node.isConstant(),
                node.getLine(),
                node.getColumn()
        );

        if (node.getInitializer() != null) {
            TipoDato initializerType = resolveType(node.getInitializer());

            if (declarada && initializerType != null) {
                if (initializerType != node.getType()) {
                    semantico.agregarError(
                            "No se puede asignar un valor de tipo " +
                                    initializerType +
                                    " a una variable de tipo " +
                                    node.getType() +
                                    ".",
                            node.getLine(),
                            node.getColumn()
                    );
                } else {
                    semantico.inicializarVariable(
                            node.getName(),
                            node.getLine(),
                            node.getColumn()
                    );
                }
            }
        }

        return null;
    }

    @Override
    public Void visitAssignment(AssignmentNode node) {
        semantico.verificarCodigoInalcanzable(
                node.getLine(),
                node.getColumn()
        );

        TipoDato expressionType = resolveType(node.getExpression());

        if (node.getOperator() == AssignmentOperator.ASSIGN) {
            semantico.verificarAsignacion(
                    node.getName(),
                    expressionType,
                    node.getLine(),
                    node.getColumn()
            );

            return null;
        }

        TipoDato variableType = semantico.obtenerTipoVariable(
                node.getName(),
                node.getLine(),
                node.getColumn()
        );

        TipoDato compoundResult = semantico.verificarOperacionAritmetica(
                variableType,
                expressionType,
                node.getLine(),
                node.getColumn()
        );

        semantico.verificarAsignacion(
                node.getName(),
                compoundResult,
                node.getLine(),
                node.getColumn()
        );
        return null;
    }

    @Override
    public Void visitExpressionStatement(ExpressionStatementNode node) {
        semantico.verificarCodigoInalcanzable(
                node.getLine(),
                node.getColumn()
        );
        resolveType(node.getExpression());
        return null;
    }

    @Override
    public Void visitIf(IfNode node) {
        semantico.verificarCodigoInalcanzable(
                node.getLine(),
                node.getColumn()
        );

        TipoDato conditionType = resolveType(node.getCondition());
        semantico.verificarCondicionBooleana(
                conditionType,
                "if",
                node.getLine(),
                node.getColumn()
        );

        semantico.entrarIf();
        node.getThenBranch().accept(this);
        semantico.salirScope();

        if (node.hasElseBranch()) {
            semantico.entrarIf();
            node.getElseBranch().accept(this);
            semantico.salirScope();
        }

        return null;
    }

    @Override
    public Void visitWhile(WhileNode node) {
        semantico.verificarCodigoInalcanzable(
                node.getLine(),
                node.getColumn()
        );

        TipoDato conditionType = resolveType(node.getCondition());
        semantico.verificarCondicionBooleana(
                conditionType,
                "while",
                node.getLine(),
                node.getColumn()
        );

        semantico.entrarWhile();
        node.getBody().accept(this);
        semantico.salirScope();
        return null;
    }

    @Override
    public Void visitReturn(ReturnNode node) {
        TipoDato returnType = null;

        if (node.hasExpression()) {
            returnType = resolveType(node.getExpression());
        }

        semantico.verificarReturn(
                returnType,
                node.getLine(),
                node.getColumn()
        );
        return null;
    }

    @Override
    public Void visitBinaryExpression(BinaryExpressionNode node) {
        TipoDato leftType = resolveType(node.getLeft());
        TipoDato rightType = resolveType(node.getRight());
        TipoDato resultType;

        switch (node.getOperator()) {
            case OR:
            case AND:
                resultType = semantico.verificarOperacionLogica(
                        leftType,
                        rightType,
                        node.getLine(),
                        node.getColumn()
                );
                break;

            case EQUAL:
            case NOT_EQUAL:
                resultType = semantico.verificarOperacionIgualdad(
                        leftType,
                        rightType,
                        node.getLine(),
                        node.getColumn()
                );
                break;

            case LESS:
            case GREATER:
            case LESS_EQUAL:
            case GREATER_EQUAL:
                resultType = semantico.verificarOperacionRelacional(
                        leftType,
                        rightType,
                        node.getLine(),
                        node.getColumn()
                );
                break;

            case ADD:
            case SUBTRACT:
            case MULTIPLY:
            case DIVIDE:
            case MODULO:
                resultType = semantico.verificarOperacionAritmetica(
                        leftType,
                        rightType,
                        node.getLine(),
                        node.getColumn()
                );
                break;

            default:
                resultType = null;
                break;
        }

        expressionTypes.put(node, resultType);
        return null;
    }

    @Override
    public Void visitUnaryExpression(UnaryExpressionNode node) {
        TipoDato operandType = resolveType(node.getOperand());
        TipoDato resultType;

        if (node.getOperator() == UnaryOperator.NOT) {
            resultType = semantico.verificarNegacion(
                    operandType,
                    node.getLine(),
                    node.getColumn()
            );
        } else {
            resultType = operandType;
        }

        expressionTypes.put(node, resultType);
        return null;
    }

    @Override
    public Void visitLiteralExpression(LiteralExpressionNode node) {
        expressionTypes.put(node, node.getType());
        return null;
    }

    @Override
    public Void visitVariableReference(VariableReferenceNode node) {
        expressionTypes.put(
                node,
                semantico.obtenerTipoVariable(
                        node.getName(),
                        node.getLine(),
                        node.getColumn()
                )
        );
        return null;
    }

    @Override
    public Void visitCallExpression(CallExpressionNode node) {
        List<TipoDato> argumentTypes = new ArrayList<>();

        for (ExpressionNode argument : node.getArguments()) {
            argumentTypes.add(resolveType(argument));
        }

        expressionTypes.put(
                node,
                semantico.verificarLlamadaFuncion(
                        node.getName(),
                        argumentTypes,
                        node.getLine(),
                        node.getColumn()
                )
        );
        return null;
    }

    private TipoDato resolveType(ExpressionNode node) {
        if (!expressionTypes.containsKey(node)) {
            node.accept(this);
        }

        return expressionTypes.get(node);
    }
}
