package ir;

import ast.*;

public class IntermediateCodeGenerator implements ast.IntermediateVisitor {
    private final IRProgram ir = new IRProgram();
    private int tempCounter = 0;
    private int labelCounter = 0;

    private String newTemp() { return "t" + (++tempCounter); }
    private String newLabel() { return "L" + (++labelCounter); }

    public IRProgram getIRProgram() { return ir; }

    @Override
    public String visit(Program p) {
        for (Function f : p.functions) {
            f.acceptIR(this);
        }
        return null;
    }

    @Override
    public String visit(Function f) {
        ir.addLabel("func_" + f.name);
        for (Stmt s : f.body) {
            // call acceptIR on statements (default no-op if not implemented)
            s.acceptIR(this);
        }
        return null;
    }

    @Override
    public String visit(VarDecl v) {
        // 1. SIEMPRE reservamos memoria para la variable nueva
        ir.add("alloc", v.name, null, null);
        
        // 2. Si además tiene un valor asignado de inmediato, generamos la asignación
        if (v.init != null) {
            String place = v.init.acceptIR(this);
            ir.add("assign", v.name, place, null);
        }
        
        return null;
    }

    @Override
    public String visit(Assign a) {
        String rhs = a.value.acceptIR(this);
        ir.add("assign", a.target, rhs, null);
        return a.target;
    }

    @Override
    public String visit(Stmt.ExprStmt s) {
        if (s.expr != null) {
            s.expr.acceptIR(this);
        }
        return null;
    }

    @Override
    public String visit(BinaryExpr b) {
        String l = b.left.acceptIR(this);
        String r = b.right.acceptIR(this);
        String t = newTemp();
        ir.add(b.op, t, l, r);
        return t;
    }

    @Override
    public String visit(LiteralExpr l) {
        // represent literal as a temp holding the constant for uniformity
        String t = newTemp();
        ir.add("const", t, l.value, null);
        return t;
    }

    @Override
    public String visit(VarExpr v) {
        return v.name;
    }

    @Override
    public String visit(CallExpr c) {
        for (Expr arg : c.args) {
            String p = arg.acceptIR(this);
            ir.add("param", p, null, null);
        }
        String t = newTemp();
        ir.add("call", t, c.name, String.valueOf(c.args.size()));
        return t;
    }

    @Override
    public String visit(IfStmt i) {
        String cond = i.cond.acceptIR(this);
        String Ltrue = newLabel();
        String Lfalse = newLabel();
        String Lend = newLabel();
        ir.add("if_goto", Ltrue, cond, null);
        ir.add("goto", Lfalse, null, null);
        ir.addLabel(Ltrue);
        if (i.thenBranch != null) i.thenBranch.acceptIR(this);
        ir.add("goto", Lend, null, null);
        ir.addLabel(Lfalse);
        if (i.elseBranch != null) i.elseBranch.acceptIR(this);
        ir.addLabel(Lend);
        return null;
    }

    @Override
    public String visit(WhileStmt w) {
        String Lstart = newLabel();
        String Lbody = newLabel();
        String Lend = newLabel();
        ir.addLabel(Lstart);
        String cond = w.cond.acceptIR(this);
        ir.add("if_goto", Lbody, cond, null);
        ir.add("goto", Lend, null, null);
        ir.addLabel(Lbody);
        if (w.body != null) w.body.acceptIR(this);
        ir.add("goto", Lstart, null, null);
        ir.addLabel(Lend);
        return null;
    }

    @Override
    public String visit(Stmt.BlockStmt block) {
        for (Stmt stmt : block.statements) {
            if (stmt != null) {
                stmt.acceptIR(this);
            }
        }
        return null;
    }

    @Override
    public String visit(ReturnStmt r) {
        if (r.value != null) {
            String p = r.value.acceptIR(this);
            ir.add("return", p, null, null);
        } else {
            ir.add("return", null, null, null);
        }
        return null;
    }

    @Override
    public String visit(UnaryExpr u) {
        String value = u.expr.acceptIR(this);
        String temp = newTemp();
        switch (u.op) {
            case "!":
                ir.add("!", temp, value, null);
                break;
            case "u-":
                ir.add("u-", temp, value, null);
                break;
            default:
                return value;
        }
        return temp;
    }
}
