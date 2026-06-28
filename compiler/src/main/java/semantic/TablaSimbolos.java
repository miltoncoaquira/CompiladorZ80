package semantic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TablaSimbolos {

    /**
     * Un nombre puede existir varias veces,
     * siempre que pertenezca a distintos scopes.
     */
    private final Map<String, List<Simbolo>> simbolos;

    public TablaSimbolos() {
        simbolos = new HashMap<>();
    }

    /**
     * Inserta un símbolo.
     *
     * Solo verifica duplicados dentro
     * del mismo scope.
     */
    public boolean insertar(Simbolo simbolo) {
        List<Simbolo> lista =
                simbolos.computeIfAbsent(
                        simbolo.getNombre(),
                        k -> new ArrayList<>());

        for (Simbolo s : lista) {
            if (s.getScope().equals(simbolo.getScope())) {
                return false;
            }
        }
        lista.add(simbolo);
        return true;
    }

    /**
     * Busca un símbolo en un scope.
     */
    public Simbolo buscar(String nombre,
                           String scope) {
        List<Simbolo> lista =
                simbolos.get(nombre);
        if (lista == null)
            return null;
        for (int i = lista.size()-1; i>=0; i--) {
            Simbolo s = lista.get(i);
            if (s.getScope().equals(scope)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Devuelve todos los símbolos
     * registrados con ese nombre.
     */
    public List<Simbolo> buscarTodos(
            String nombre) {
        return simbolos.getOrDefault(
                nombre,
                new ArrayList<>());
    }

    /**
     * Elimina todos los símbolos
     * pertenecientes a un scope.
     */
    public void eliminarScope(String scope) {
        for (List<Simbolo> lista :
                simbolos.values()) {
            lista.removeIf(
                    s -> s.getScope().equals(scope));
        }
    }

    /**
     * Vacía la tabla.
     */
    public void limpiar() {
        simbolos.clear();
    }

    /**
     * Devuelve todos los símbolos.
     */
    public Collection<List<Simbolo>>
    obtenerSimbolos() {
        return simbolos.values();
    }

    /**
     * Busca un símbolo recorriendo
     * todos los scopes padres.
     */
    public Simbolo buscarVisible(
            String nombre,
            String scope) {

        String actual = scope;

        while (actual != null) {

            Simbolo s = buscar(nombre, actual);

            if (s != null) {

                return s;

            }

            int indice = actual.lastIndexOf('/');

            if (indice == -1) {

                actual = null;

            } else {

                actual = actual.substring(0, indice);

            }

        }

        return null;

    }

    /**
     * Imprime la tabla.
     */
    public void imprimir() {
        System.out.println(
                "\n========== TABLA DE SÍMBOLOS ==========\n");
        for (List<Simbolo> lista :
                simbolos.values()) {
            for (Simbolo s : lista) {
                System.out.println(s);
            }
        }
        System.out.println(
                "\n=======================================\n");
    }

    public String obtenerTablaComoTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== TABLA DE SÍMBOLOS ==========\n\n");
        for (List<Simbolo> lista : simbolos.values()) {
            for (Simbolo s : lista) {
                sb.append(s).append("\n");
            }
        }
        sb.append("\n=======================================\n");
        return sb.toString();
    }
}