package semantic;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorSemantico {

    private final TablaSimbolos tabla;
    private final Scope scope;
    private final List<ErrorSemantico> errores;
    private TipoDato retornoFuncionActual = null;
    private String nombreFuncionActual = null;
    private boolean retornoEncontrado = false;
    private boolean codigoInalcanzable = false;
    private int lineaFuncionActual;
    private int columnaFuncionActual;
    private StringBuilder reporte = new StringBuilder();

    public AnalizadorSemantico() {
        tabla = new TablaSimbolos();
        scope = new Scope();
        errores = new ArrayList<>();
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

    public void agregarError(
            String mensaje,
            int linea,
            int columna) {
        errores.add(
                new ErrorSemantico(
                        mensaje,
                        linea,
                        columna
                )
        );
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
    codigoInalcanzable = false;
    retornoEncontrado = false;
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
        declararParametro(
                nombre,
                tipo,
                linea,
                columna,
                true
        );
    }

    public void declararParametro(
            String nombre,
            TipoDato tipo,
            int linea,
            int columna,
            boolean registrarEnFirma){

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

        if (registrarEnFirma) {
            Simbolo funcion = tabla.buscarVisible(
                    scope.getFuncionActual(),
                    "global"
            );

            if(funcion != null){
                funcion.agregarParametro(tipo);
            }
        }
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
        return declararFuncion(
                nombre,
                retorno,
                List.of(),
                linea,
                columna
        );
    }

    public boolean declararFuncion(
            String nombre,
            TipoDato retorno,
            List<TipoDato> parametros,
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
            for (TipoDato parametro : parametros) {
                simbolo.agregarParametro(parametro);
            }
        }

        if(!insertado){
            agregarError(
                    "La función \"" +
                            nombre +
                            "\" ya fue declarada.",
                    linea,
                    columna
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
        for(int i=0;i<argumentos.size();i++){
            TipoDato esperado =
                    simbolo.getParametros().get(i);

            TipoDato recibido =
                    argumentos.get(i);

            if(esperado != recibido){
                errores.add(
                        new ErrorSemantico(
                                "Argumento " + (i+1)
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
    * ===========================
    * PARÁMETROS DE FUNCIONES
    * ===========================
    */

    /* public void agregarParametroFuncion(TipoDato tipo){
        String nombreFuncion = scope.getFuncionActual();

        System.out.println("Funcion actual = " + nombreFuncion);

        if(nombreFuncion == null){
            System.out.println("NO HAY FUNCION ACTUAL");
            return;
        }

        Simbolo funcion = tabla.buscarVisible(
                nombreFuncion,
                "global"
        );

        if(funcion != null){
            funcion.agregarParametro(tipo);
            System.out.println(
                    "Parametro agregado a "
                    + funcion.getNombre()
                    + ": "
                    + tipo
            );
            System.out.println(
                    "Cantidad de parametros: "
                    + funcion.getParametros().size()
            );
        }
    } */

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

        if(simbolo.getTipo() != tipoExpresion){
            errores.add(
                    new ErrorSemantico(
                            "No se puede asignar un valor de tipo " +
                            tipoExpresion +
                            " a una variable de tipo " +
                            simbolo.getTipo() +
                            ".",
                            linea,
                            columna
                    )
            );

            return false;
        }

        simbolo.setInicializado(true);
        simbolo.setUtilizado(true);

        return true;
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

    public void verificarCondicionBooleana(
            TipoDato tipoCondicion,
            String contexto,
            int linea,
            int columna) {
        if (tipoCondicion == null) {
            return;
        }

        if (tipoCondicion != TipoDato.BOOL) {
            agregarError(
                    "La condición de " +
                            contexto +
                            " debe ser de tipo BOOL.",
                    linea,
                    columna
            );
        }
    }

    /*
    * =====================================
    * RETURN
    * =====================================
    */

    public void verificarReturn(
            TipoDato tipoRetornado,
            int linea,
            int columna){

        retornoEncontrado = true;

        if(retornoFuncionActual == null){
            return;
        }

        // return;

        if(tipoRetornado == null){
            if (retornoFuncionActual != TipoDato.VOID) {
                agregarError(
                        "La función \"" +
                                nombreFuncionActual +
                                "\" debe retornar un valor de tipo " +
                                retornoFuncionActual + ".",
                        linea,
                        columna
                );
            }

            return;
        }

        // return expresion;

        if (retornoFuncionActual == TipoDato.VOID) {
            agregarError(
                    "La función \"" +
                            nombreFuncionActual +
                            "\" no debe retornar un valor.",
                    linea,
                    columna
            );
            codigoInalcanzable = true;
            return;
        }

        if(retornoFuncionActual != tipoRetornado){
            agregarError(
                    "La función \"" +
                            nombreFuncionActual +
                            "\" retorna " +
                            tipoRetornado +
                            ", pero esperaba " +
                            retornoFuncionActual +
                            ".",
                    linea,
                    columna
            );
        }

        codigoInalcanzable = true;
    }

    public void verificarCodigoInalcanzable(
            int linea,
            int columna){
        if(codigoInalcanzable){
            errores.add(
                new ErrorSemantico(
                    "Código inalcanzable después de un return.",
                    linea,
                    columna
                )
            );
        }
    }

    public void verificarVariablesNoUtilizadas(){
        errores.removeIf(e ->
            e.getMensaje().contains("nunca utilizada"));
        for(List<Simbolo> lista : tabla.obtenerSimbolos()){
            for(Simbolo simbolo : lista){
                if(simbolo.getCategoria() == CategoriaSimbolo.VARIABLE
                        && !simbolo.estaUtilizado()){
                    errores.add(
                        new ErrorSemantico(
                            "La variable \"" +
                            simbolo.getNombre() +
                            "\" fue declarada pero nunca utilizada.",
                            simbolo.getLinea(),
                            simbolo.getColumna()
                        )
                    );
                }
            }
        }
    }

    /*
    * =====================================
    * DEPURACIÓN
    * =====================================
    */

    public void imprimirEstado() {

        System.out.println("\n========== ANÁLISIS SEMÁNTICO ==========\n");

        verificarVariablesNoUtilizadas();   

        tabla.imprimir();

        imprimirErrores();

        System.out.println("\n=======================================\n");

    }

}

