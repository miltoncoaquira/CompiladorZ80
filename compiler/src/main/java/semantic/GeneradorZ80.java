package semantic;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashSet;

public class GeneradorZ80 {
    private StringBuilder codigoZ80;
    private StringBuilder seccionDatos;
    private int contadorMult = 0;
    private int contadorDiv = 0;
    private int contadorMod = 0;    
    private int contadorIf = 0;
    private int contadorWhile = 0;
    private int contadorCmp = 0;
    private final HashSet<String> variablesDeclaradas = new HashSet<>();
    private String ultimoParametro = null;

    public GeneradorZ80() {
        codigoZ80 = new StringBuilder();
        seccionDatos = new StringBuilder();
        inicializar();
        contadorMult = 0;
        contadorDiv = 0;
    }

    private void inicializar() {
        codigoZ80.append("; --- INICIO DEL PROGRAMA Z80 (MINIZ) ---\n");
        codigoZ80.append("ORG &7530\n\n");

        codigoZ80.append("JP func_main\n\n");
    }

    public void declararVariable(String nombreVariable) {
        codigoZ80.append("; Declaracion de variable: ").append(nombreVariable).append("\n");
        seccionDatos.append("_").append(asmNombre(nombreVariable)).append(":\n    DEFB 0\n");
    }

    public void declararVariable(String nombreVariable, String valor) {
        codigoZ80.append("; Declaracion de variable: ").append(nombreVariable).append(" = ").append(valor).append("\n");
        codigoZ80.append("    LD A,").append(valor).append("\n");
        codigoZ80.append("    LD (").append(asmNombre(nombreVariable)).append("), A\n\n");
        seccionDatos.append("_").append(asmNombre(nombreVariable)).append(":\n    DEFB 0\n");
    }

    public void compilarSuma(String nombreVariable, String valor1, String valor2) {
        codigoZ80.append("; Declaracion y suma: ").append(nombreVariable).append(" = ").append(valor1).append(" + ").append(valor2).append("\n");
        codigoZ80.append("    LD A,").append(valor1).append("\n");
        codigoZ80.append("    LD B,").append(valor2).append("\n");
        codigoZ80.append("    ADD A,B\n");
        codigoZ80.append("    LD (").append(asmNombre(nombreVariable)).append("), A\n\n");
        seccionDatos.append("_").append(asmNombre(nombreVariable)).append(":\n    DEFB 0\n");
    }

    // Métodos simplificados: compilarAsignacionVariable, compilarSumaVarNum, etc.
    public void compilarAsignacionVariable(String variableDestino, String variableOrigen) {
        codigoZ80.append("; Declaracion y copia: ").append(variableDestino).append(" = ").append(variableOrigen).append("\n");
        codigoZ80.append("    LD A,(").append(asmNombre(variableOrigen)).append(")\n");
        codigoZ80.append("    LD (").append(asmNombre(variableDestino)).append("), A\n\n");
        seccionDatos.append("_").append(asmNombre(variableDestino)).append(":\n    DEFB 0\n");
    }

    public void compilarReasignacionNumero(String variable, String numero) {
        codigoZ80.append("; Reasignacion: ").append(variable).append(" = ").append(numero).append("\n");
        codigoZ80.append("    LD A,").append(numero).append("\n");
        codigoZ80.append("    LD (").append(asmNombre(variable)).append("), A\n\n");
    }

    public void compilarReasignacionVariable(String idDestino, String idOrigen) {
        codigoZ80.append("; Reasignacion: ").append(idDestino).append(" = ").append(idOrigen).append("\n");
        codigoZ80.append("    LD A,(").append(asmNombre(idOrigen)).append(")\n");
        codigoZ80.append("    LD (").append(asmNombre(idDestino)).append("), A\n\n");
    }

    public void compilarPrint(String id) {
        codigoZ80.append("; --- PRINT (").append(asmNombre(id)).append(") ---\n");
        codigoZ80.append("    LD A,(").append(asmNombre(id)).append(")\n");
        codigoZ80.append("    OUT (1),A       ; Envia el valor al puerto de salida 1\n\n");
    }

    public String[] compilarInicioIf(String id, String op, String num) {
        contadorIf++;
        String etiquetaFalsa = "FALSO_" + contadorIf;
        String etiquetaFin = "FIN_IF_" + contadorIf;
        codigoZ80.append("; --- IF (").append(asmNombre(id)).append(" ").append(op).append(" ").append(num).append(") ---\n");
        codigoZ80.append("    LD A,(").append(asmNombre(id)).append(")\n");
        codigoZ80.append("    CP ").append(num).append("\n");
        switch(op) {
            case "==": codigoZ80.append("    JR NZ,").append(etiquetaFalsa).append("\n"); break;
            case "!=": codigoZ80.append("    JR Z,").append(etiquetaFalsa).append("\n"); break;
            case "<":  codigoZ80.append("    JR NC,").append(etiquetaFalsa).append("\n"); break;
            case "<=": codigoZ80.append("    JR C,").append(etiquetaFalsa).append("\n"); codigoZ80.append("    JR NZ,").append(etiquetaFalsa).append("\n"); break;
            case ">=": codigoZ80.append("    JR C,").append(etiquetaFalsa).append("\n"); break;
            case ">":  codigoZ80.append("    JR C,").append(etiquetaFalsa).append("\n"); codigoZ80.append("    JR Z,").append(etiquetaFalsa).append("\n"); break;
        }
        return new String[]{etiquetaFalsa, etiquetaFin};
    }

    public void saltarAlFin(String etiquetaFin) {
        codigoZ80.append("    JR ").append(etiquetaFin).append("\n");
    }

    public void colocarEtiqueta(String etiqueta) {
        codigoZ80.append(etiqueta).append(":\n");
    }

    public String[] compilarInicioWhile(String id, String op, String num) {
        contadorWhile++;
        String etiquetaInicio = "WHILE_INICIO_" + contadorWhile;
        String etiquetaFin = "WHILE_FIN_" + contadorWhile;
        codigoZ80.append("; --- WHILE (").append(asmNombre(id)).append(" ").append(op).append(" ").append(num).append(") ---\n");
        codigoZ80.append(etiquetaInicio).append(":\n");
        codigoZ80.append("    LD A,(").append(asmNombre(id)).append(")\n");
        codigoZ80.append("    CP ").append(num).append("\n");
        switch(op) {
            case "==": codigoZ80.append("    JR NZ,").append(etiquetaFin).append("\n"); break;
            case "!=": codigoZ80.append("    JR Z,").append(etiquetaFin).append("\n"); break;
            case "<":  codigoZ80.append("    JR NC,").append(etiquetaFin).append("\n"); break;
            case "<=": codigoZ80.append("    JR C,").append(etiquetaFin).append("\n"); codigoZ80.append("    JR NZ,").append(etiquetaFin).append("\n"); break;
            case ">=": codigoZ80.append("    JR C,").append(etiquetaFin).append("\n"); break;
            case ">":  codigoZ80.append("    JR C,").append(etiquetaFin).append("\n"); codigoZ80.append("    JR Z,").append(etiquetaFin).append("\n"); break;
        }
        return new String[]{etiquetaInicio, etiquetaFin};
    }

    public void compilarReasignacionSumaVarNum(String idDestino, String idOrigen, String num) {
        codigoZ80.append("; Reasignacion Suma: ").append(idDestino).append(" = ").append(idOrigen).append(" + ").append(num).append("\n");
        codigoZ80.append("    LD A,(").append(asmNombre(idOrigen)).append(")\n");
        codigoZ80.append("    ADD A,").append(num).append("\n");
        codigoZ80.append("    LD (").append(asmNombre(idDestino)).append("), A\n\n");
    }

    public void compilarArchivo(String rutaArchivo) {
        try {
            FileWriter fichero = new FileWriter(rutaArchivo);
            PrintWriter escritor = new PrintWriter(fichero);
            escritor.print(codigoZ80.toString());
            escritor.print("\n");
            escritor.print("; ------------------------\n");
            escritor.print("; Runtime\n");
            escritor.print("; ------------------------\n\n");
            escritor.print("func_print:\n");
            escritor.print("    ; TODO -> imprimir A en pantalla\n");
            escritor.print("    RET\n\n");
            escritor.print("; --- SECCION DE DATOS (MEMORIA) ---\n");
            escritor.print(seccionDatos.toString());

            escritor.print("\nEND\n");
            escritor.close();
            System.out.println("ÉXITO: Archivo Z80 generado en: " + rutaArchivo);
        } catch (IOException e) {
            System.err.println("Error al crear el archivo ASM: " + e.getMessage());
        }
    }

    private String asmNombre(String nombre) {
        if (nombre.startsWith("t")) {
            return "tmp_" + nombre.substring(1);
        }
        return "var_" + nombre;
    }

    private void reservarVariable(String nombre){
        if(nombre == null)
            return;
        if(variablesDeclaradas.contains(nombre))
            return;
        variablesDeclaradas.add(nombre);
        seccionDatos
                .append(asmNombre(nombre))
                .append(":\n")
                .append("    DEFB 0\n");
    }

    public void traducirIR(ir.IRProgram programaIR) {
        codigoZ80.append("; --- TRADUCCIÓN DE CÓDIGO INTERMEDIO A Z80 ---\n\n");

        for (ir.IRInstruction inst : programaIR.getInstructions()) {
            
            // 1. Manejo de Etiquetas (Labels)
            if ("label".equals(inst.op)) {
                colocarEtiqueta(inst.result);
                continue;
            }

            // Imprimimos la instrucción IR como comentario para depurar fácilmente
            codigoZ80.append("; IR -> ").append(inst.toString()).append("\n");

            // 2. Traducción de Operaciones
            switch (inst.op) {
                case "alloc":
                    // Reserva de memoria para una variable (Ej. int x)
                    reservarVariable(inst.result);
                    break;

                case "const":
                    String valor = inst.arg1;
                    // Conversión de constantes booleanas
                    if ("true".equals(valor)) {
                        valor = "1";
                    } else if ("false".equals(valor)) {
                        valor = "0";
                    }
                    codigoZ80.append("    LD A,")
                            .append(valor)
                            .append("\n");
                    codigoZ80.append("    LD (")
                            .append(asmNombre(inst.result))
                            .append("),A\n");
                    reservarVariable(inst.result);
                    break;

                case "assign":
                    // Asignación directa (Ej. x = t1)
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    break;

                case "+":
                    // Suma (Ej. t2 = t1 + x)
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); 
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    ADD A,B\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    reservarVariable(inst.result);
                    break;
                    
                case "-":
                    // Resta: a - b
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); // B tiene el sustraendo (b)
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n"); // A tiene el minuendo (a)
                    codigoZ80.append("    SUB B\n");   // A = A - B
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    reservarVariable(inst.result);
                    break;

                case "*":
                    // Multiplicación (Sumas repetitivas)
                    contadorMult++;
                    String loopMult = "MULT_LOOP_" + contadorMult;
                    String finMult = "MULT_END_" + contadorMult;

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    LD C,A\n"); // C = Cantidad de veces a sumar
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); // B = Valor a sumar
                    codigoZ80.append("    LD A,0\n"); // A = Acumulador (Resultado inicial 0)
                    
                    // Si multiplicamos por 0, saltar al final
                    codigoZ80.append("    LD D,0\n");
                    codigoZ80.append("    CP C\n");
                    codigoZ80.append("    JR Z,").append(finMult).append("\n");
                    
                    codigoZ80.append(loopMult).append(":\n");
                    codigoZ80.append("    ADD A,B\n"); // Sumar B al acumulador
                    codigoZ80.append("    DEC C\n");    // Restar 1 al contador
                    codigoZ80.append("    JR NZ,").append(loopMult).append("\n"); // Repetir si C no es 0
                    
                    codigoZ80.append(finMult).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    
                    // ¡ESTA ES LA LÍNEA QUE CREA LA VARIABLE _t5 EN LA MEMORIA!
                    reservarVariable(inst.result);
                    break;

                case "/":
                    // División (Restas repetitivas)
                    contadorDiv++;
                    String loopDiv = "DIV_LOOP_" + contadorDiv;
                    String finDiv = "DIV_END_" + contadorDiv;

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); // B = Divisor
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n"); // A = Dividendo
                    codigoZ80.append("    LD C,0\n"); // C = Cociente (Resultado)
                    
                    codigoZ80.append(loopDiv).append(":\n");
                    codigoZ80.append("    CP B\n"); // Comparar A con B
                    codigoZ80.append("    JR C,").append(finDiv).append("\n"); // Si A < B, termina la división
                    codigoZ80.append("    SUB B\n"); // Restar B de A
                    codigoZ80.append("    INC C\n"); // Sumar 1 al cociente
                    codigoZ80.append("    JR ").append(loopDiv).append("\n");
                    
                    codigoZ80.append(finDiv).append(":\n");
                    codigoZ80.append("    LD A,C\n"); // Movemos el cociente a A para guardarlo
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    reservarVariable(inst.result);
                    break;

                case "%":
                    // Módulo (Es igual a la división, pero guardamos el residuo)
                    contadorMod++;
                    String loopMod = "MOD_LOOP_" + contadorMod;
                    String finMod = "MOD_END_" + contadorMod;

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); // B = Divisor
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n"); // A = Dividendo
                    
                    codigoZ80.append(loopMod).append(":\n");
                    codigoZ80.append("    CP B\n"); // Comparar A con B
                    codigoZ80.append("    JR C,").append(finMod).append("\n"); // Si A < B, el residuo ya quedó en A
                    codigoZ80.append("    SUB B\n"); // Restar B de A
                    codigoZ80.append("    JR ").append(loopMod).append("\n");
                    
                    codigoZ80.append(finMod).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("), A\n");
                    reservarVariable(inst.result);
                    break;

                case "if_goto":
                    // Salto condicional. En tu IR, arg1 es la condición. 
                    // Si la condición (variable temporal) no es cero, saltamos.
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    CP 0\n");
                    codigoZ80.append("    JR NZ,").append(inst.result).append("\n");
                    break;

                case "goto":
                    // Salto incondicional (Ej. goto L1)
                    codigoZ80.append("    JP ").append(inst.result).append("\n");
                    break;
                    
                case "&&":
                    contadorCmp++;
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    OR A\n");
                    codigoZ80.append("    JR Z,AND_FALSE_").append(contadorCmp).append("\n");

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    OR A\n");
                    codigoZ80.append("    JR Z,AND_FALSE_").append(contadorCmp).append("\n");

                    codigoZ80.append("    LD A,1\n");
                    codigoZ80.append("    JR AND_END_").append(contadorCmp).append("\n");

                    codigoZ80.append("AND_FALSE_").append(contadorCmp).append(":\n");
                    codigoZ80.append("    LD A,0\n");

                    codigoZ80.append("AND_END_").append(contadorCmp).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("),A\n");

                    reservarVariable(inst.result);
                    break;

                case "||":
                    contadorCmp++;

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");
                    codigoZ80.append("    OR A\n");
                    codigoZ80.append("    JR NZ,OR_TRUE_").append(contadorCmp).append("\n");

                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    OR A\n");
                    codigoZ80.append("    JR NZ,OR_TRUE_").append(contadorCmp).append("\n");

                    codigoZ80.append("    LD A,0\n");
                    codigoZ80.append("    JR OR_END_").append(contadorCmp).append("\n");

                    codigoZ80.append("OR_TRUE_").append(contadorCmp).append(":\n");
                    codigoZ80.append("    LD A,1\n");

                    codigoZ80.append("OR_END_").append(contadorCmp).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("),A\n");

                    reservarVariable(inst.result);
                    break;
                
                case "!":
                    contadorCmp++;

                    String notTrue = "NOT_TRUE_" + contadorCmp;
                    String notEnd  = "NOT_END_" + contadorCmp;

                    // Cargar el operando
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n");

                    // Comparar con 0
                    codigoZ80.append("    CP 0\n");

                    // Si era 0 → verdadero (1)
                    codigoZ80.append("    JR Z,").append(notTrue).append("\n");

                    // Si era distinto de 0 → falso (0)
                    codigoZ80.append("    LD A,0\n");
                    codigoZ80.append("    JR ").append(notEnd).append("\n");

                    // Resultado verdadero
                    codigoZ80.append(notTrue).append(":\n");
                    codigoZ80.append("    LD A,1\n");

                    codigoZ80.append(notEnd).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("),A\n");

                    reservarVariable(inst.result);
                    break;

                case "param":
                    ultimoParametro = inst.result;
                    break;

                case "call":
                    if (ultimoParametro != null) {
                        codigoZ80.append("    LD A,(")
                                .append(asmNombre(ultimoParametro))
                                .append(")\n");
                    }
                    codigoZ80.append("    CALL func_")
                            .append(inst.arg1)
                            .append("\n");
                    codigoZ80.append("    LD (")
                            .append(asmNombre(inst.result))
                            .append("),A\n");

                    reservarVariable(inst.result);
                    ultimoParametro = null;
                    break;

                case "==":
                case "!=":
                case "<":
                case "<=":
                case ">":
                case ">=":
                    // Lógica para evaluar operadores relacionales y devolver 1 o 0
                    contadorCmp++;
                    String labelTrue = "CMP_TRUE_" + contadorCmp;
                    String labelEnd = "CMP_END_" + contadorCmp;

                    // Para comparar a y b, cargamos arg2 en B y arg1 en A
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg2)).append(")\n");
                    codigoZ80.append("    LD B,A\n"); 
                    codigoZ80.append("    LD A,(").append(asmNombre(inst.arg1)).append(")\n"); 
                    codigoZ80.append("    CP B\n"); // Realiza A - B y actualiza las banderas
                    
                    // Saltamos según la bandera que dejó el comando CP (Compare)
                    switch (inst.op) {
                        case "==": codigoZ80.append("    JR Z,").append(labelTrue).append("\n"); break;
                        case "!=": codigoZ80.append("    JR NZ,").append(labelTrue).append("\n"); break;
                        case "<":  codigoZ80.append("    JR C,").append(labelTrue).append("\n"); break;
                        case "<=": 
                            codigoZ80.append("    JR C,").append(labelTrue).append("\n"); 
                            codigoZ80.append("    JR Z,").append(labelTrue).append("\n"); 
                            break;
                        case ">":  
                            // A > B significa que no hay Carry y no es Zero
                            codigoZ80.append("    JR Z,").append(labelEnd).append("_FALSE\n"); 
                            codigoZ80.append("    JR C,").append(labelEnd).append("_FALSE\n"); 
                            codigoZ80.append("    JR ").append(labelTrue).append("\n"); 
                            break;
                        case ">=": 
                            codigoZ80.append("    JR NC,").append(labelTrue).append("\n"); 
                            break;
                    }
                    
                    // --- Bloque Falso ---
                    if (inst.op.equals(">")) {
                        codigoZ80.append(labelEnd).append("_FALSE:\n");
                    }
                    codigoZ80.append("    LD A,0\n"); // 0 = Falso
                    codigoZ80.append("    JR ").append(labelEnd).append("\n");
                    
                    // --- Bloque Verdadero ---
                    codigoZ80.append(labelTrue).append(":\n");
                    codigoZ80.append("    LD A,1\n"); // 1 = Verdadero
                    
                    // --- Fin de la comparación ---
                    codigoZ80.append(labelEnd).append(":\n");
                    codigoZ80.append("    LD (").append(asmNombre(inst.result)).append("),A\n"); // Guardamos 1 o 0 en la variable temporal
                    
                    // ¡AQUÍ ESTÁ LA LÍNEA QUE FALTABA! Reserva de memoria para _t3, _t4, _t5...
                    reservarVariable(inst.result);
                    break;
                    
                case "return":
                    codigoZ80.append("    RET\n");
                    break;

                default:
                    codigoZ80.append("    ; TODO -> Operacion IR no soportada: ").append(inst.op).append("\n");
                    break;
            }
            codigoZ80.append("\n");
        }
    }

    public void limpiar() {
        codigoZ80.setLength(0);
        seccionDatos.setLength(0);
        variablesDeclaradas.clear();
        inicializar();
        contadorMult = 0;
        contadorDiv = 0;
        contadorIf = 0;
        contadorWhile = 0;
    }
}
