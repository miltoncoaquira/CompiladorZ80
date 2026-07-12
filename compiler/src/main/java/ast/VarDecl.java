package ast;

import semantic.TipoDato;

public class VarDecl extends Stmt {
    public final TipoDato tipo;
    public final String name;
    public final Expr init; // may be null
    public final boolean constante;

    public VarDecl(TipoDato tipo, String name, Expr init, boolean constante, int linea, int columna) {
        this.tipo = tipo;
        this.name = name;
        this.init = init;
        this.constante = constante;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
