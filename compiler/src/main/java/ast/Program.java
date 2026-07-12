package ast;

import java.util.List;


public class Program extends ASTNode {
    public final List<Function> functions;

    public Program(List<Function> functions, int linea, int columna) {
        this.functions = functions;
        this.linea = linea;
        this.columna = columna;
    }

    public void accept(ASTVisitor visitor) { visitor.visit(this); }
    public String acceptIR(IntermediateVisitor v) { return v.visit(this); }
}
