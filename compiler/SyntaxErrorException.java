/**
 * Excepción lanzada cuando hay un error sintáctico en el análisis
 */
package prueba;

public class SyntaxErrorException extends Exception {
    private int line;
    private int column;
    private String token;
    
    public SyntaxErrorException(int line, int column, String token) {
        super("Error sintáctico en línea " + (line + 1) + ", columna " + (column + 1) + " cerca de: " + token);
        this.line = line;
        this.column = column;
        this.token = token;
    }
    
    public int getLine() {
        return line + 1;
    }
    
    public int getColumn() {
        return column + 1;
    }
    
    public String getToken() {
        return token;
    }
}
