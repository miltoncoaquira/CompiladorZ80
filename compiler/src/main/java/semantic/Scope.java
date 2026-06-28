package semantic;

import java.util.Stack;

public class Scope {

    private final Stack<String> scopes;

    private int contadorIf;

    private int contadorWhile;

    private int contadorBloque;

    private String funcionActual;

    public Scope() {

        scopes = new Stack<>();

        scopes.push("global");

        funcionActual = null;

    }

    /*
     * ===========================
     * ENTRAR A UN ÁMBITO
     * ===========================
     */

    public void entrarFuncion(String nombre){

        funcionActual = nombre;

        scopes.push(getScopeActual() + "/funcion_" + nombre);

    }

    public void entrarIf() {

        contadorIf++;

        scopes.push(getScopeActual() + "/if_" + contadorIf);

    }

    public void entrarWhile() {

        contadorWhile++;

        scopes.push(getScopeActual() + "/while_" + contadorWhile);

    }

    public void entrarBloque() {

        contadorBloque++;

        scopes.push(getScopeActual() + "/bloque_" + contadorBloque);

    }

    /*
     * ===========================
     * SALIR
     * ===========================
     */

    public void salirScope() {
    if (scopes.size() > 1) {
        scopes.pop();
    }

    if(!getScopeActual().contains("/funcion_")){
        funcionActual = null;
    }
}

    /*
     * ===========================
     * CONSULTAS
     * ===========================
     */

    public String getScopeActual() {
        return scopes.peek();
    }

    /**
     * Devuelve:
     *
     * global/main/if
     *
     * ↓
     *
     * global/main
     *
     * ↓
     *
     * global
     */
    public String getScopePadre() {

        String actual = getScopeActual();

        int indice = actual.lastIndexOf('/');

        if (indice == -1) {
            return null;
        }

        return actual.substring(0, indice);

    }

    public String getFuncionActual(){

        return funcionActual;

    }

    public boolean esGlobal() {

        return scopes.size() == 1;

    }
}