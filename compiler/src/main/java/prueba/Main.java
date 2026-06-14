// import java.io.FileReader;

// public class Main {
//     public static void main(String[] args) {
//         try {
//             LexerZ80 lexer = new LexerZ80(new FileReader("src/test/java/prueba.txt"));
//             ParserZ80 parser = new ParserZ80(lexer);

//             parser.parse();

//             System.out.println("Analisis sintactico correcto.");
//         } catch (Exception e) {
//             System.out.println("Error durante el analisis.");
//             e.printStackTrace();
//         }
//     }
// }