import java.io.StringReader;

public class TestParser {
    public static void main(String[] args) {
        try {
            String code = "u8 x; x = 5;";
            StringReader reader = new StringReader(code);
            LexerZ80 lexer = new LexerZ80(reader);
            ParserZ80 parser = new ParserZ80(lexer);
            
            System.out.println("Iniciando parse...");
            Object result = parser.parse();
            System.out.println("Parse exitoso: " + result);
        } catch (Exception e) {
            System.out.println("Excepción tipo: " + e.getClass().getName());
            System.out.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
