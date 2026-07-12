package ast;

import java.util.List;
import semantic.TipoDato;

public class Function extends ASTNode {
    public final TipoDato returnType;
    public final String name;
    public final List<Param> params;
    public final List<Stmt> body;

    public Function(TipoDato returnType, String name, List<Param> params, List<Stmt> body, int linea, int columna) {
        this.returnType = returnType;
        this.name = name;
        this.params = params;
        this.body = body;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }

    public static class Param {
        public final String name;
        public final TipoDato tipo;
        public int linea;
        public int columna;
        public Param(String name, TipoDato tipo, int linea, int columna) {
            this.name = name;
            this.tipo = tipo;
            this.linea = linea;
            this.columna = columna;
        }
    }
}
