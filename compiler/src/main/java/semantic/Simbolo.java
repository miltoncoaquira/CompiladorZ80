package semantic;

import java.util.ArrayList;
import java.util.List;

public class Simbolo {
    private String nombre;
    private TipoDato tipo;
    private CategoriaSimbolo categoria;
    private String scope;
    private boolean constante;
    private boolean inicializado;
    private boolean utilizado;
    private boolean definido;
    private int linea;
    private int columna;
    private List<TipoDato> parametros;

    // Constructor
    public Simbolo(String nombre,
                   TipoDato tipo,
                   CategoriaSimbolo categoria,
                   String scope,
                   boolean constante,
                   boolean inicializado,
                   int linea,
                   int columna) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.categoria = categoria;
        this.scope = scope;
        this.constante = constante;
        this.inicializado = inicializado;
        this.utilizado = false;
        this.definido = false;
        this.linea = linea;
        this.columna = columna;
        this.parametros = new ArrayList<>();
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public TipoDato getTipo() {
        return tipo;
    }

    public CategoriaSimbolo getCategoria() {
        return categoria;
    }

    public String getScope() {
        return scope;
    }

    public boolean esConstante() {
        return constante;
    }

    public boolean estaInicializado() {
        return inicializado;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }

    public List<TipoDato> getParametros(){
        return parametros;
    }

    // Setters
    public void setInicializado(boolean inicializado) {
        this.inicializado = inicializado;
    }

    public void setUtilizado(boolean utilizado) {
        this.utilizado = utilizado;
    }

    public void setDefinido(boolean definido) {
        this.definido = definido;
    }

    public boolean estaDefinido() {
        return definido;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    @Override
    public String toString() {

        String texto = String.format(
                "[%s] %s (%s) Scope=%s Const=%s Init=%s",
                categoria,
                nombre,
                tipo,
                scope,
                constante,
                inicializado
        );

        if(categoria == CategoriaSimbolo.FUNCION){
            texto += " Parametros=" + parametros;
        }

        return texto;
    }

    public void agregarParametro(TipoDato tipo){
        parametros.add(tipo);
    }

    public boolean estaUtilizado() {
        return utilizado;
    }
}