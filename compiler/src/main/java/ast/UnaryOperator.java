package ast;

public enum UnaryOperator {
    NEGATE("-"),
    NOT("!");

    private final String lexeme;

    UnaryOperator(String lexeme) {
        this.lexeme = lexeme;
    }

    public String getLexeme() {
        return lexeme;
    }
}
