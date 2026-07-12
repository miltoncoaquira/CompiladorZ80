package semantic;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorSemantico {

    private final TablaSimbolos tabla;
    private final Scope scope;
    private final List<ErrorSemantico> errores;
    private final List<String> advertencias;
    private TipoDato retornoFuncionActual = null;
    private String nombreFuncionActual = null;
    private boolean retornoEncontrado = false;
    private int lineaFuncionActual;
    private int columnaFuncionActual;
    private StringBuilder reporte = new StringBuilder();

    public AnalizadorSemantico() {
        tabla = new TablaSimbolos();
        scope = new Scope();
        errores = new ArrayList<>();
        advertencias = new ArrayList<>();
        registrarFuncionesInternas();
    }

    public TablaSimbolos getTablaSimbolos() {
        return tabla;
    }
    public Scope getScope() {
        return scope;
    }

    public List<ErrorSemantico> getErrores() {
        return errores;
    }

    public List<String> getAdvertencias() {
        return advertencias;
    }

    private void registrarFuncionesInternas() {
        Simbolo print = new Simbolo(
                "print",
                TipoDato.VOID,
                CategoriaSimbolo.FUNCION,
                "global",
                false,
                true,
                0,
                0
        );
        // print recibe un parámetro U8
        print.agregarParametro(TipoDato.U8);
        tabla.insertar(print);
    }

    public void limpiarReporte() {
    reporte.setLength(0);
    }

    public String obtenerReporte() {
        return reporte.toString();
    }

    /*
    * ===========================
    * SCOPES
    * ===========================
    */
    public void entrarFuncion(String nombre){
        scope.entrarFuncion(nombre);
    }

    public void entrarIf(){
        scope.entrarIf();
    }

    public void entrarWhile(){
        scope.entrarWhile();
    }

    public void entrarBloque(){
        scope.entrarBloque();
    }

    public void salirScope(){
        // Durante la depuración conservamos las variables
        // para mostrarlas en la tabla de símbolos.
        //tabla.eliminarScope(scope.getScopeActual());

        scope.salirScope();
    }

    public void entrarFuncion(
            String nombre,
            TipoDato tipoRetorno,
            int linea,
            int columna){
        scope.entrarFuncion(nombre);
        nombreFuncionActual = nombre;
        retornoFuncionActual = tipoRetorno;
        lineaFuncionActual = linea;
        columnaFuncionActual = columna;
        retornoEncontrado = false;
    }

    public void salirFuncion(){
        if(retornoFuncionActual != TipoDato.VOID && !retornoEncontrado){
            errores.add(
                new ErrorSemantico(
                    "La función \"" +
                    nombreFuncionActual +
                    "\" debe retornar un valor de tipo " +
                    retornoFuncionActual + ".",
                    lineaFuncionActual,
                    columnaFuncionActual
                )
            );
        }
        scope.salirScope();
        nombreFuncionActual = null;
        retornoFuncionActual = null;
        retornoEncontrado = false;
    }

    public void agregarAdvertencia(String mensaje) {
        advertencias.add(mensaje);
    }

    /*
    * =====================================
    * DECLARACIÓN DE VARIABLES
    * =====================================
    */

    public boolean declararVariable(
            String nombre,
            TipoDato tipo,
            boolean constante,
            int linea,
            int columna) {

        Simbolo simbolo = new Simbolo(
                nombre,
                tipo,
                constante
                        ? CategoriaSimbolo.CONSTANTE
                        : CategoriaSimbolo.VARIABLE,
                scope.getScopeActual(),
                constante,
                false,
                linea,
                columna
        );

        boolean insertado =
                tabla.insertar(simbolo);

        if (!insertado) {
            errores.add(
                    new ErrorSemantico(
                            "La variable \"" + nombre +
                                    "\" ya fue declarada.",
                            linea,
                            columna
                    )
            );
        }

        return insertado;
    }

    public void declararParametro(
            String nombre,
            TipoDato tipo,
            int linea,
            int columna){

        declararVariable(
                nombre,
                tipo,
                false,
                linea,
                columna
        );

        // NUEVO
        inicializarVariable(
                nombre,
                linea,
                columna
        );

        Simbolo funcion = tabla.buscarVisible(
                scope.getFuncionActual(),
                "global"
        );

        if(funcion != null){
            funcion.agregarParametro(tipo);
        }
    }


    public void analizarAST(ast.Program program) {
        if (program == null) {
            return;
        }

        for (ast.Function function : program.functions) {
            analizarFuncion(function);
        }
    }

    private void analizarFuncion(ast.Function function) {
        if (function == null) {
            return;
        }
        declararFuncion(
                function.name,
                function.returnType,
                function.linea,
                function.columna
        );
        entrarFuncion(
                function.name,
                function.returnType,
                function.linea,
                function.columna
        );
        for (ast.Function.Param param : function.params) {
            if (param != null) {
                declararParametro(
                        param.name,
                        param.tipo,
                        param.linea,
                        param.columna
                );
            }
        }
        boolean flujoTerminado = false;
        for (ast.Stmt stmt : function.body) {

            if (flujoTerminado) {
                errores.add(
                    new ErrorSemantico(
                        "Código inalcanzable después de un return.",
                        stmt.linea,
                        stmt.columna
                    )
                );
                continue;
            }
            flujoTerminado = analizarStmt(stmt);
        }
        salirFuncion();
    }

    private boolean analizarStmt(ast.Stmt stmt) {
        if (stmt == null) {
            return false;
        }

        if (stmt instanceof ast.VarDecl) {
            ast.VarDecl decl = (ast.VarDecl) stmt;
            declararVariable(
                    decl.name,
                    decl.tipo,
                    decl.constante,
                    decl.linea,
                    decl.columna
            );
            if (decl.init != null) {
                TipoDato tipoInit = evaluarTipoExpr(decl.init);
                if (tipoInit != null) {
                    Simbolo simbolo = buscarVariable(
                            decl.name,
                            decl.linea,
                            decl.columna
                    );
                    if (simbolo != null) {
                        TipoDato tipoVariable = simbolo.getTipo();
                        if (tipoVariable == tipoInit ||
                            (esEntero(tipoVariable) && esEntero(tipoInit))) {
                            simbolo.setInicializado(true);
                            simbolo.setDefinido(true);
                        } else {
                            errores.add(
                                new ErrorSemantico(
                                    "No se puede asignar un valor de tipo "
                                    + tipoInit +
                                    " a una variable de tipo "
                                    + tipoVariable + ".",
                                    decl.linea,
                                    decl.columna
                                )
                            );
                        }
                    }
                }
            }
        } else if (stmt instanceof ast.Assign) {
            ast.Assign assign = (ast.Assign) stmt;
            TipoDato tipoExpr = evaluarTipoExpr(assign.value);
            verificarAsignacion(assign.target, tipoExpr, assign.linea, assign.columna);
            marcarDefinicion(assign.target, assign.linea, assign.columna);
            marcarUso(assign.target, assign.linea, assign.columna);
        } else if (stmt instanceof ast.Stmt.ExprStmt) {
            ast.Stmt.ExprStmt exprStmt = (ast.Stmt.ExprStmt) stmt;
            if (exprStmt.expr != null) {
                evaluarTipoExpr(exprStmt.expr);
            }
        } else if (stmt instanceof ast.Stmt.BlockStmt) {
            ast.Stmt.BlockStmt block =
                    (ast.Stmt.BlockStmt) stmt;
            entrarBloque();
            boolean flujoTerminado = false;
            for (ast.Stmt s : block.statements) {
                if (flujoTerminado) {
                    errores.add(
                        new ErrorSemantico(
                            "Código inalcanzable después de un return.",
                            s.linea,
                            s.columna
                        )
                    );
                    continue;
                }
                flujoTerminado = analizarStmt(s);
            }
            salirScope();
            return flujoTerminado;
        } else if (stmt instanceof ast.IfStmt) {
            ast.IfStmt ifStmt = (ast.IfStmt) stmt;
            entrarIf();
            if (ifStmt.cond != null) {
                TipoDato tipoCondicion = evaluarTipoExpr(ifStmt.cond);
                if (tipoCondicion != TipoDato.BOOL) {
                    errores.add(
                        new ErrorSemantico(
                            "La condición del IF debe ser de tipo BOOL.",
                            ifStmt.linea,
                            ifStmt.columna
                        )
                    );
                }
            }
            boolean terminaThen = false;
            boolean terminaElse = false;
            if (ifStmt.thenBranch != null) {
                terminaThen = analizarStmt(ifStmt.thenBranch);
            }
            if (ifStmt.elseBranch != null) {
                terminaElse = analizarStmt(ifStmt.elseBranch);
            }
            salirScope();
            if (ifStmt.elseBranch == null) {
                return false;
            }
            return terminaThen && terminaElse;
        } else if (stmt instanceof ast.WhileStmt) {
            ast.WhileStmt whileStmt = (ast.WhileStmt) stmt;
            entrarWhile();
            if (whileStmt.cond != null) {
                TipoDato tipoCondicion = evaluarTipoExpr(whileStmt.cond);
                if (tipoCondicion != TipoDato.BOOL) {
                    errores.add(
                        new ErrorSemantico(
                            "La condición del WHILE debe ser de tipo BOOL.",
                            whileStmt.linea,
                            whileStmt.columna
                        )
                    );
                }
            }
            if (whileStmt.body != null) {
                analizarStmt(whileStmt.body);
            }
            salirScope();
            return false;
        } else if (stmt instanceof ast.ReturnStmt) {
            ast.ReturnStmt returnStmt = (ast.ReturnStmt) stmt;
            TipoDato tipoRetorno =
                returnStmt.value != null
                    ? evaluarTipoExpr(returnStmt.value)
                    : null;
            verificarReturn(
                    tipoRetorno,
                    returnStmt.linea,
                    returnStmt.columna
            );
            return true;
        }
        return false;
    }

    public TipoDato evaluarTipoExpr(ast.Expr e) {
        if (e == null) return null;
        if (e instanceof ast.LiteralExpr) {
            return ((ast.LiteralExpr) e).tipo;
        }
        if (e instanceof ast.VarExpr) {
            ast.VarExpr v = (ast.VarExpr) e;
            // Usamos tu método maestro que SÍ marca el uso de la variable
            return obtenerTipoVariable(
                    v.name,
                    v.linea,
                    v.columna
            );
        }
        
        if (e instanceof ast.BinaryExpr) {
            ast.BinaryExpr b = (ast.BinaryExpr) e;
            TipoDato ti = evaluarTipoExpr(b.left);
            TipoDato td = evaluarTipoExpr(b.right);
            if (ti == null || td == null) {
                return null;
            }
            switch (b.op) {
                // Operaciones aritméticas
                case "+":
                case "-":
                case "*":
                case "/":
                case "%":
                    return verificarOperacionAritmetica(
                            ti,
                            td,
                            b.linea,
                            b.columna
                    );
                // Operaciones relacionales
                case "<":
                case ">":
                case "<=":
                case ">=":
                    return verificarOperacionRelacional(
                            ti,
                            td,
                            b.linea,
                            b.columna
                    );
                // Igualdad
                case "==":
                case "!=":
                    return verificarOperacionIgualdad(
                            ti,
                            td,
                            b.linea,
                            b.columna
                    );
                // Operadores lógicos
                case "&&":
                case "||":
                    return verificarOperacionLogica(
                            ti,
                            td,
                            b.linea,
                            b.columna
                    );
                default:
                    errores.add(
                        new ErrorSemantico(
                            "Operador no soportado: " + b.op,
                            b.linea,
                            b.columna
                        )
                    );
                    return null;
            }
        }
        if (e instanceof ast.UnaryExpr) {
            ast.UnaryExpr u = (ast.UnaryExpr) e;
            TipoDato tipoExpr = evaluarTipoExpr(u.expr);
            if (tipoExpr == null)
                return null;

            switch (u.op) {
                case "!":
                    if (tipoExpr != TipoDato.BOOL) {
                        errores.add(new ErrorSemantico(
                                "El operador ! solo puede aplicarse a BOOL",
                                u.linea, u.columna));
                        return null;
                    }
                    return TipoDato.BOOL;
                case "u-":
                    switch (tipoExpr) {
                        case U8:
                            return TipoDato.I8;
                        case I8:
                            return TipoDato.I8;
                        case U16:
                            return TipoDato.I16;
                        case I16:
                            return TipoDato.I16;
                        default:
                            errores.add(
                                new ErrorSemantico(
                                    "El operador - solo puede aplicarse a tipos numéricos",
                                    u.linea,
                                    u.columna
                                )
                            );
                            return null;
                    }
                default:
                    return tipoExpr;
            }
        }
        if (e instanceof ast.CallExpr) {
            ast.CallExpr c = (ast.CallExpr) e;
            java.util.List<TipoDato> args = new java.util.ArrayList<>();
            for (ast.Expr arg : c.args) {
                args.add(evaluarTipoExpr(arg));
            }
            return verificarLlamadaFuncion(
                    c.name,
                    args,
                    c.linea,
                    c.columna
            );
        }
        return null;
    }

    {/* BUSQUEDA DE VARIABLE */}

    public Simbolo buscarVariable(
            String nombre,
            int linea,
            int columna) {

        Simbolo simbolo =
                tabla.buscarVisible(
                        nombre,
                        scope.getScopeActual());

        if (simbolo == null) {
            errores.add(
                    new ErrorSemantico(
                            "La variable \"" +
                                    nombre +
                                    "\" no ha sido declarada.",
                            linea,
                            columna
                    )
            );
        }

        return simbolo;
    }

    public Simbolo buscarFuncion(
            String nombre,
            int linea,
            int columna) {

        Simbolo simbolo =
                tabla.buscarVisible(
                        nombre,
                        "global");

        if (simbolo == null) {
            errores.add(
                    new ErrorSemantico(
                            "La función \"" +
                                    nombre +
                                    "\" no ha sido declarada.",
                            linea,
                            columna
                    )
            );
        }

        return simbolo;
    }
    
    /*
    * =====================================
    * FUNCIONES
    * =====================================
    */

    public boolean declararFuncion(
            String nombre,
            TipoDato retorno,
            int linea,
            int columna){

        Simbolo simbolo = new Simbolo(
                nombre,
                retorno,
                CategoriaSimbolo.FUNCION,
                "global",
                false,
                true,
                linea,
                columna
        );

        boolean insertado = tabla.insertar(simbolo);

        if(insertado){
            nombreFuncionActual = nombre;
            retornoFuncionActual = retorno;
            retornoEncontrado = false;
        }

        if(!insertado){
            errores.add(
                    new ErrorSemantico(
                            "La función \""
                                    + nombre +
                                    "\" ya fue declarada.",
                            linea,
                            columna
                    )
            );
        }

        return insertado;
    }

    public TipoDato verificarLlamadaFuncion(

            String nombre,
            List<TipoDato> argumentos,
            int linea,
            int columna){

        Simbolo simbolo =
            buscarFuncion(
                    nombre,
                    linea,
                    columna);

        if(simbolo == null){
            return TipoDato.VOID;
        }

        if(simbolo.getCategoria() != CategoriaSimbolo.FUNCION){
            errores.add(
                    new ErrorSemantico(
                            "\"" + nombre +
                            "\" no es una función.",
                            linea,
                            columna
                    )
            );

            return TipoDato.VOID;
        }

        // Verificar cantidad de parámetros
        if(argumentos.size() != simbolo.getParametros().size()){
            errores.add(
                    new ErrorSemantico(
                            "La función \"" + nombre +
                            "\" esperaba " +
                            simbolo.getParametros().size() +
                            " argumentos y recibió " +
                            argumentos.size() + ".",
                            linea,
                            columna
                    )
            );

            return simbolo.getTipo();
        }

        // Verificar tipo de cada parámetro
        for (int i = 0; i < argumentos.size(); i++) {
            TipoDato esperado = simbolo.getParametros().get(i);
            TipoDato recibido = argumentos.get(i);
            // print acepta cualquier entero
            if (nombre.equals("print")) {
                if (recibido == TipoDato.U8 ||
                    recibido == TipoDato.I8 ||
                    recibido == TipoDato.U16 ||
                    recibido == TipoDato.I16 ||
                    recibido == TipoDato.BOOL) {

                    continue;
                }
            }
            if (esperado != recibido) {
                errores.add(
                    new ErrorSemantico(
                        "Argumento " + (i + 1)
                        + ": esperaba "
                        + esperado
                        + " pero recibió "
                        + recibido + ".",
                        linea,
                        columna
                    )
                );
            }
        }
        return simbolo.getTipo();
    }

    /*
    * =====================================
    * INICIALIZACIÓN
    * =====================================
    */

    public void inicializarVariable(
            String nombre,
            int linea,
            int columna) {

        Simbolo simbolo =
                buscarVariable(
                        nombre,
                        linea,
                        columna);

        if (simbolo != null) {
            simbolo.setInicializado(true);
        }
    }

    public void imprimirErrores(){
        if(errores.isEmpty()){
            System.out.println(
                    "No existen errores semánticos.");
            return;
        }

        for(ErrorSemantico e: errores){
            System.out.println(e);
        }
    }

    public String obtenerErroresComoTexto() {
        StringBuilder sb = new StringBuilder();
        if (errores.isEmpty()) {
            sb.append("No existen errores semánticos.\n");
            return sb.toString();
        }
        for (ErrorSemantico e : errores) {
            sb.append(e).append("\n");
        }
        return sb.toString();
    }

    public String generarReporteSemantico() {
        verificarVariablesNoUtilizadas();
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("            ANÁLISIS SEMÁNTICO\n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append(tabla.obtenerTablaComoTexto());
        sb.append("\n");
        if (!advertencias.isEmpty()) {
            sb.append("\n========== ADVERTENCIAS ==========\n");
            for (String advertencia : advertencias) {
                sb.append("- ").append(advertencia).append("\n");
            }
            sb.append("\n");
        }
        sb.append(obtenerErroresComoTexto());
        sb.append("\n═══════════════════════════════════════════════\n");
        return sb.toString();
    }

    /*
    * =====================================
    * ASIGNACIONES
    * =====================================
    */

    public boolean verificarAsignacion(
            String nombre,
            TipoDato tipoExpresion,
            int linea,
            int columna){
        Simbolo simbolo =
                buscarVariable(nombre, linea, columna);

        if(simbolo == null){
            return false;
        }
        if(simbolo.esConstante()){
            errores.add(
                    new ErrorSemantico(
                            "No se puede modificar la constante '" +
                            nombre + "'.",
                            linea,
                            columna
                    )
            );
            return false;
        }
        if(tipoExpresion == null){
            return false;
        }
        TipoDato tipoVariable = simbolo.getTipo();
        // ----------------------------
        // MISMO TIPO
        // ----------------------------
        if(tipoVariable == tipoExpresion){
            simbolo.setInicializado(true);
            return true;
        }
        // ----------------------------
        // CONVERSIONES ENTRE ENTEROS
        // ----------------------------
        if(esEntero(tipoVariable) && esEntero(tipoExpresion)){
            simbolo.setInicializado(true);
            return true;
        }
        // ----------------------------
        // ERROR
        // ----------------------------
        errores.add(
                new ErrorSemantico(
                        "No se puede asignar un valor de tipo "
                        + tipoExpresion +
                        " a una variable de tipo "
                        + tipoVariable +
                        ".",
                        linea,
                        columna
                )
        );
        return false;
    }

    private boolean esEntero(TipoDato tipo) {
        return tipo == TipoDato.U8
            || tipo == TipoDato.I8
            || tipo == TipoDato.U16
            || tipo == TipoDato.I16;
    }

    /*
    * =====================================
    * TIPOS
    * =====================================
    */

    public TipoDato verificarOperacionAritmetica(
            TipoDato izquierdo,
            TipoDato derecho,
            int linea,
            int columna){

        if(izquierdo == null || derecho == null){
            return null;
        }

        if(izquierdo == TipoDato.BOOL ||
        derecho == TipoDato.BOOL){
            errores.add(
                    new ErrorSemantico(
                            "No se pueden realizar operaciones aritméticas con BOOL.",
                            linea,
                            columna
                    )
            );

            return null;
        }

        if(izquierdo == TipoDato.CHAR ||
        derecho == TipoDato.CHAR){
            errores.add(
                    new ErrorSemantico(
                            "No se pueden realizar operaciones aritméticas con CHAR.",
                            linea,
                            columna
                    )
            );

            return null;
        }

        return izquierdo;
    }

    public TipoDato verificarOperacionRelacional(
            TipoDato izquierdo,
            TipoDato derecho,
            int linea,
            int columna){

        if(izquierdo == null || derecho == null){
            return null;
        }

        if(izquierdo == TipoDato.BOOL ||
        derecho == TipoDato.BOOL){

            errores.add(
                new ErrorSemantico(
                    "No se pueden comparar valores booleanos con operadores relacionales.",
                    linea,
                    columna
                )
            );

            return null;
        }

        return TipoDato.BOOL;
    }

    public TipoDato verificarOperacionIgualdad(
            TipoDato izquierdo,
            TipoDato derecho,
            int linea,
            int columna){

        if(izquierdo == null || derecho == null){
            return null;
        }

        if(izquierdo != derecho){

            errores.add(
                    new ErrorSemantico(
                            "No se pueden comparar tipos distintos (" +
                                    izquierdo + " y " + derecho + ").",
                            linea,
                            columna
                    )
            );

            return null;
        }

        return TipoDato.BOOL;
    }

    public TipoDato verificarOperacionLogica(
            TipoDato izquierdo,
            TipoDato derecho,
            int linea,
            int columna){

        if(izquierdo == null || derecho == null){
            return null;
        }

        if(izquierdo != TipoDato.BOOL ||
        derecho != TipoDato.BOOL){

            errores.add(
                    new ErrorSemantico(
                            "Los operadores lógicos requieren operandos BOOL.",
                            linea,
                            columna
                    )
            );

            return null;
        }

        return TipoDato.BOOL;
    }

    public TipoDato verificarNegacion(
            TipoDato tipo,
            int linea,
            int columna){

        if(tipo == null){
            return null;
        }

        if(tipo != TipoDato.BOOL){

            errores.add(
                    new ErrorSemantico(
                            "El operador ! solo puede aplicarse a BOOL.",
                            linea,
                            columna
                    )
            );

            return null;
        }

        return TipoDato.BOOL;
    }

    /*
    * =====================================
    * CONSULTA DE TIPOS
    * =====================================
    */

    public TipoDato obtenerTipoVariable(
            String nombre,
            int linea,
            int columna){

        Simbolo simbolo =
                buscarVariable(nombre, linea, columna);

        if(simbolo == null){
            return null;
        }

        if(!simbolo.estaInicializado()){
            errores.add(
                new ErrorSemantico(
                    "La variable \"" +
                    nombre +
                    "\" no ha sido inicializada.",
                    linea,
                    columna
                )
            );
        }
        simbolo.setUtilizado(true);
        return simbolo.getTipo();
    }

    // Marca un uso (lectura) explícito de una variable
    public void marcarUso(String nombre, int linea, int columna) {
        Simbolo s = tabla.buscarVisible(nombre, scope.getScopeActual());
        if (s != null) {
            s.setUtilizado(true);
        }
    }

    // Marca una definicion/escritura explícita de una variable
    public void marcarDefinicion(String nombre, int linea, int columna) {
        Simbolo s = tabla.buscarVisible(nombre, scope.getScopeActual());
        if (s != null) {
            s.setDefinido(true);
            s.setInicializado(true);
        }
    }

    /*
    * =====================================
    * RETURN
    * =====================================
    */

    public void verificarReturn(TipoDato tipoRetornado, int linea, int columna) {
        retornoEncontrado = true;

        if (retornoFuncionActual == null) {
            return;
        }

        // Caso 1: Hicieron un "return;" vacío
        if (tipoRetornado == null) {
            if (retornoFuncionActual != TipoDato.VOID) {
                errores.add(new ErrorSemantico(
                    "La función \"" + nombreFuncionActual + "\" debe retornar un valor de tipo " + retornoFuncionActual + ".",
                    linea, columna
                ));
            }
            return; // Detenemos la validación aquí para que no caiga en el Caso 2
        }

        // Caso 2: Hicieron un "return expresion;"
        if (retornoFuncionActual != tipoRetornado) {
            errores.add(new ErrorSemantico(
                "La función \"" + nombreFuncionActual + "\" retorna " + tipoRetornado + ", pero esperaba " + retornoFuncionActual + ".",
                linea, columna
            ));
        }
    }

    public void verificarVariablesNoUtilizadas(){
        errores.removeIf(e ->
            e.getMensaje().contains("nunca utilizada"));
        for(List<Simbolo> lista : tabla.obtenerSimbolos()){
            for(Simbolo simbolo : lista){
                if(simbolo.getCategoria() == CategoriaSimbolo.VARIABLE
                        && !simbolo.estaUtilizado()){
                    advertencias.add(
                        "La variable \"" +
                        simbolo.getNombre() +
                        "\" fue declarada pero nunca utilizada."
                    );
                }
            }
        }
    }

}

