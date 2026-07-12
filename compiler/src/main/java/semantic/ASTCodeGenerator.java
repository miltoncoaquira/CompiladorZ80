package semantic;

import ast.*;
import java.util.List;
import ir.IntermediateCodeGenerator;

public class ASTCodeGenerator implements ASTVisitor {

    private final AnalizadorSemantico sem;
    private final GeneradorZ80 gen;
    private final IntermediateCodeGenerator irGen;

    public ASTCodeGenerator(AnalizadorSemantico sem, GeneradorZ80 gen) {
        this.sem = sem;
        this.gen = gen;
        this.irGen = new IntermediateCodeGenerator();
    }

    @Override
    public void visit(Program p) {
        for (Function f : p.functions) {
            f.accept(this);
        }
    }

    @Override
    public void visit(Function f) {
        sem.declararFuncion(f.name, f.returnType, 0, 0);
        sem.entrarFuncion(f.name, f.returnType, 0, 0);
        // params
        for (Function.Param param : f.params) {
            sem.declararParametro(param.name, param.tipo, 0, 0);
        }
        // Generar IR de la función y su cuerpo (el IR generator visitará las sentencias)
        f.acceptIR(irGen);

        // body (generación ASM)
        for (Stmt s : f.body) {
            s.accept(this);
        }
        sem.salirFuncion();
    }

    @Override
    public void visit(VarDecl v) {
        sem.declararVariable(v.name, v.tipo, false, 0, 0);
        if (v.init != null) {
            // simple initializers
            if (v.init instanceof LiteralExpr) {
                gen.declararVariable(v.name, ((LiteralExpr) v.init).value);
            } else {
                gen.declararVariable(v.name);
            }
        } else {
            gen.declararVariable(v.name);
        }
        // Generar IR para la declaración si corresponde
        if (irGen != null) v.acceptIR(irGen);
    }

    @Override
    public void visit(Assign a) {
        Expr e = a.value;
        if (e instanceof LiteralExpr) {
            gen.compilarReasignacionNumero(a.target, ((LiteralExpr) e).value);
        } else if (e instanceof VarExpr) {
            gen.compilarReasignacionVariable(a.target, ((VarExpr) e).name);
        } else if (e instanceof BinaryExpr) {
            BinaryExpr b = (BinaryExpr) e;
            // support var + num only for now
            if (b.op.equals("+")) {
                if (b.left instanceof VarExpr && b.right instanceof LiteralExpr) {
                    gen.compilarReasignacionSumaVarNum(a.target, ((VarExpr) b.left).name, ((LiteralExpr) b.right).value);
                } else if (b.left instanceof LiteralExpr && b.right instanceof VarExpr) {
                    // try reversed
                    gen.compilarReasignacionSumaVarNum(a.target, ((VarExpr) b.right).name, ((LiteralExpr) b.left).value);
                } else if (b.left instanceof VarExpr && b.right instanceof VarExpr) {
                    // fallback: copy left into target then add right as literal 0 (best effort)
                    gen.compilarAsignacionVariable(a.target, ((VarExpr) b.left).name);
                } else {
                    // unsupported: assign zero as safe fallback
                    gen.compilarReasignacionNumero(a.target, "0");
                }
            } else {
                // unsupported ops: fallback to zero
                gen.compilarReasignacionNumero(a.target, "0");
            }
        } else {
            // unsupported expression
            gen.compilarReasignacionNumero(a.target, "0");
        }
        // Generar IR para la asignación
        if (irGen != null) a.acceptIR(irGen);
    }

    @Override
    public void visit(IfStmt i) {
        // Simplified: evaluate condition only supports var op num where op is relational
        // Placeholders: generate labels and branches by delegating to GeneradorZ80 helpers
        // For simplicity, try to support conditions like (id < num)
        if (i.cond instanceof BinaryExpr) {
            BinaryExpr b = (BinaryExpr) i.cond;
            if (b.left instanceof VarExpr && b.right instanceof LiteralExpr) {
                String[] et = gen.compilarInicioIf(((VarExpr) b.left).name, b.op, ((LiteralExpr) b.right).value);
                // then branch
                if (i.thenBranch != null) i.thenBranch.accept(this);
                gen.saltarAlFin(et[1]);
                gen.colocarEtiqueta(et[0]);
                if (i.elseBranch != null) i.elseBranch.accept(this);
                gen.colocarEtiqueta(et[1]);
                return;
            }
        }
        // fallback: visit then only
        if (i.thenBranch != null) i.thenBranch.accept(this);
        if (i.elseBranch != null) i.elseBranch.accept(this);
        // Generar IR para el if
        if (irGen != null) i.acceptIR(irGen);
    }

    @Override
    public void visit(WhileStmt w) {
        if (w.cond instanceof BinaryExpr) {
            BinaryExpr b = (BinaryExpr) w.cond;
            if (b.left instanceof VarExpr && b.right instanceof LiteralExpr) {
                String[] et = gen.compilarInicioWhile(((VarExpr) b.left).name, b.op, ((LiteralExpr) b.right).value);
                // body
                if (w.body != null) w.body.accept(this);
                gen.saltarAlFin(et[0]);
                gen.colocarEtiqueta(et[1]);
                return;
            }
        }
        if (w.body != null) w.body.accept(this);
        if (irGen != null) w.acceptIR(irGen);
    }

    @Override
    public void visit(ReturnStmt r) {
        // Simple: no code emission other than marking semantic return
        if (r.value != null && r.value instanceof LiteralExpr) {
            // no-op
        }
        if (irGen != null) r.acceptIR(irGen);
    }

    @Override
    public void visit(Stmt.ExprStmt s) {
        if (s.expr != null) {
            s.expr.accept(this);
        }
    }

    @Override
    public void visit(Stmt.BlockStmt block) {

        for (Stmt stmt : block.statements) {
            if (stmt != null) {
                stmt.accept(this);
            }
        }

    }

    @Override
    public void visit(UnaryExpr u) {
        u.expr.accept(this);
    }

    @Override
    public void visit(LiteralExpr l) { /* handled by parents */ }

    @Override
    public void visit(VarExpr v) { /* handled by parents */ }

    @Override
    public void visit(BinaryExpr b) { /* handled by parents */ }

    @Override
    public void visit(CallExpr c) { /* not implemented */ }
}
