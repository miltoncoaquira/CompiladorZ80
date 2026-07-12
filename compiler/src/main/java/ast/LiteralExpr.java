package ast;

import semantic.TipoDato;

public class LiteralExpr extends Expr {
    public final String value; // store text
    public final TipoDato tipo;

    public LiteralExpr(String value, TipoDato tipo, int linea, int columna) {
        this.value = value;
        this.tipo = tipo;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
